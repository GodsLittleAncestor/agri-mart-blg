package com.qst.crop.module.finance;

import com.qst.crop.common.BusinessException;
import com.qst.crop.entity.Bank;
import com.qst.crop.entity.FarmerProfile;
import com.qst.crop.entity.Finance;
import com.qst.crop.entity.FinanceLog;
import com.qst.crop.entity.FinanceRepayment;
import com.qst.crop.mapper.BankMapper;
import com.qst.crop.mapper.FarmerProfileMapper;
import com.qst.crop.mapper.FinanceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 助农金融：资质前置校验、五步申请、银行审批链、放款生成还款计划、贷后还款
 *
 * 状态机：0已提交 1审批中 2待签约 3已放款·还款中 4已驳回 5已结清 6已取消
 */
@Service
@RequiredArgsConstructor
public class FinanceService {

    private final FinanceMapper financeMapper;
    private final BankMapper bankMapper;
    private final FarmerProfileMapper farmerMapper;

    /** 等级 → 可贷上限（元） */
    private static final Map<String, Integer> LEVEL_LIMIT = Map.of("A", 300000, "B", 200000, "C", 100000);
    /** 等级 → 利率折扣（B 基准，A 下浮 10%，C 上浮 10%） */
    private static final Map<String, BigDecimal> LEVEL_RATE = Map.of(
            "A", new BigDecimal("0.90"), "B", BigDecimal.ONE, "C", new BigDecimal("1.10"));
    /** 等级门槛排序：D < C < B < A */
    private static int levelRank(String level) {
        return switch (level == null ? "" : level) {
            case "A" -> 3;
            case "B" -> 2;
            case "C" -> 1;
            default -> 0;
        };
    }

    public List<Bank> products() {
        return bankMapper.selectAll();
    }

    /* ================= 农户：授信概览 ================= */

    /** 我的等级 + 可贷额度 + 利率折扣 + 可申请产品（按等级门槛过滤） */
    public Map<String, Object> creditSummary(String userName) {
        FarmerProfile profile = farmerMapper.selectByFarmerName(userName);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("profile", profile);
        if (profile == null || profile.getLevel() == null || profile.getLevel().isBlank()) {
            data.put("qualified", false);
            data.put("message", "尚未评定资质等级，请先到资质中心填写经营档案");
            data.put("limit", 0);
            data.put("banks", List.of());
            return data;
        }
        if (profile.getCertStatus() == null || profile.getCertStatus() != 2) {
            data.put("qualified", false);
            data.put("message", profile.getCertStatus() != null && profile.getCertStatus() == 1
                    ? "资质认证审核中，通过后即可申请贷款" : "请先完成农户认证，通过后即可申请贷款");
            data.put("limit", 0);
            data.put("banks", List.of());
            return data;
        }
        String level = profile.getLevel();
        if ("D".equals(level)) {
            data.put("qualified", false);
            data.put("message", "当前等级 D 暂不支持信用贷款，请在资质中心完善经营信息后重新评定");
            data.put("limit", 0);
            data.put("banks", List.of());
            return data;
        }
        data.put("qualified", true);
        data.put("level", level);
        int limit = LEVEL_LIMIT.get(level);
        data.put("limit", limit);
        // 在途借款与剩余可贷额度
        BigDecimal activeDebt = financeMapper.sumActiveByUser(userName);
        data.put("activeDebt", activeDebt);
        data.put("available", BigDecimal.valueOf(limit).subtract(activeDebt).max(BigDecimal.ZERO));
        data.put("rateFactor", LEVEL_RATE.get(level));
        List<Bank> banks = new ArrayList<>();
        for (Bank b : bankMapper.selectAll()) {
            if (levelRank(level) >= levelRank(b.getMinLevel())) {
                banks.add(b);
            }
        }
        banks.sort((a, b) -> a.getRate().compareTo(b.getRate()));
        data.put("banks", banks);
        return data;
    }

    /* ================= 农户：提交申请（校验链） ================= */

    public Integer apply(Finance finance, String userName) {
        FarmerProfile profile = farmerMapper.selectByFarmerName(userName);
        if (profile == null) {
            throw new BusinessException("请先到资质中心填写经营档案并评定等级");
        }
        if (profile.getCertStatus() == null || profile.getCertStatus() != 2) {
            throw new BusinessException("请先完成农户认证，认证通过后才能申请贷款");
        }
        String level = profile.getLevel();
        if (level == null || level.isBlank()) {
            throw new BusinessException("请先到资质中心完成资质等级评定");
        }
        if ("D".equals(level)) {
            throw new BusinessException("当前等级 D 暂不支持信用贷款，请先提升资质等级");
        }
        Bank bank = bankMapper.selectById(finance.getBankId());
        if (bank == null) {
            throw new BusinessException("贷款产品不存在");
        }
        if (levelRank(level) < levelRank(bank.getMinLevel())) {
            throw new BusinessException("该产品要求 " + bank.getMinLevel() + " 级及以上资质，当前等级 " + level);
        }
        if (finance.getMoney() == null || finance.getMoney().doubleValue() <= 0) {
            throw new BusinessException("请填写借款金额");
        }
        int limit = LEVEL_LIMIT.get(level);
        // 累计在途负债：本次金额 + 在途合计（待受理/审批中/待签约/还款中）不得超过等级上限
        BigDecimal active = financeMapper.sumActiveByUser(userName);
        BigDecimal available = BigDecimal.valueOf(limit).subtract(active);
        if (finance.getMoney().compareTo(available) > 0) {
            throw new BusinessException("可贷额度不足：等级 " + level + " 上限 " + (limit / 10000)
                    + " 万，在途 " + active.stripTrailingZeros().toPlainString()
                    + " 元，剩余可贷 " + available.stripTrailingZeros().toPlainString() + " 元");
        }
        if (finance.getMoney().compareTo(bank.getMoney()) > 0) {
            throw new BusinessException("申请金额不能超过产品额度 " + bank.getMoney() + " 元");
        }
        if (finance.getRepayment() == null || finance.getRepayment() <= 0) {
            finance.setRepayment(bank.getRepayment());
        }
        if (finance.getRepayMethod() == null || finance.getRepayMethod().isBlank()) {
            finance.setRepayMethod("等额本息");
        }
        if (finance.getPurpose() == null || finance.getPurpose().isBlank()) {
            throw new BusinessException("请选择借款用途");
        }
        // 利率 = 产品基准年化 × 等级折扣（保留 2 位）
        BigDecimal rate = bank.getRate().multiply(LEVEL_RATE.get(level)).setScale(2, RoundingMode.HALF_UP);
        finance.setOwnName(userName);
        finance.setRate(rate);
        finance.setLevelSnapshot(level);
        financeMapper.insert(finance);

        FinanceLog log = new FinanceLog();
        log.setFinanceId(finance.getFinanceId());
        log.setAction("提交申请");
        log.setOperator(userName);
        log.setRole("farmer");
        log.setRemark(finance.getPurpose() + " · " + finance.getMoney().stripTrailingZeros().toPlainString() + " 元");
        financeMapper.insertLog(log);
        return finance.getFinanceId();
    }

    /* ================= 农户：撤回 / 签约 / 还款 ================= */

    public void cancel(Integer financeId, String userName) {
        Finance finance = requireOwn(financeId, userName);
        if (finance.getStatus() != 0) {
            throw new BusinessException("银行已受理，无法撤回");
        }
        financeMapper.updateStatus(financeId, 6, "农户撤回申请");
        log(financeId, "撤回申请", userName, "farmer", "农户主动撤回");
    }

    @Transactional(rollbackFor = Exception.class)
    public void sign(Integer financeId, String userName) {
        Finance finance = requireOwn(financeId, userName);
        if (finance.getStatus() != 2) {
            throw new BusinessException("当前状态不可签约");
        }
        String contractNo = "RXT-" + LocalDate.now().toString().replace("-", "") + "-" + financeId;
        financeMapper.updateSign(financeId, contractNo);
        log(financeId, "签约确认", userName, "farmer", "已确认《借款合同》与《征信授权书》，合同号 " + contractNo);
    }

    /** 按期还款（repaymentId 指定某一期）或一键结清（repaymentId 为空） */
    @Transactional(rollbackFor = Exception.class)
    public void repay(Integer financeId, String userName, Integer repaymentId) {
        Finance finance = requireOwn(financeId, userName);
        if (finance.getStatus() != 3) {
            throw new BusinessException("当前状态不可还款");
        }
        List<FinanceRepayment> plan = financeMapper.listPlan(financeId);
        if (plan.isEmpty()) {
            throw new BusinessException("还款计划不存在");
        }
        if (repaymentId != null) {
            FinanceRepayment term = plan.stream().filter(t -> t.getId().equals(repaymentId) && t.getStatus() == 0)
                    .findFirst().orElseThrow(() -> new BusinessException("该期已还或不存在"));
            financeMapper.markRepaid(repaymentId);
            log(financeId, "还款", userName, "farmer",
                    "第 " + term.getTermNo() + " 期已还 " + term.getTotal() + " 元");
        } else {
            // 提前结清：最早未还期正常还本付息，其后期数豁免利息只还本金
            List<FinanceRepayment> unpaid = plan.stream().filter(t -> t.getStatus() == 0).toList();
            BigDecimal waived = BigDecimal.ZERO;
            boolean first = true;
            for (FinanceRepayment t : unpaid) {
                if (first) {
                    financeMapper.markRepaid(t.getId());
                    first = false;
                } else {
                    waived = waived.add(t.getInterest());
                    financeMapper.markSettledWaiveInterest(t.getId());
                }
            }
            log(financeId, "结清", userName, "farmer",
                    "提前结清全部剩余期数，豁免后续利息 " + waived.stripTrailingZeros().toPlainString() + " 元");
        }
        if (financeMapper.countUnpaid(financeId) == 0) {
            financeMapper.updateStatus(financeId, 5, "已结清");
            log(financeId, "已结清", userName, "farmer", "全部期数结清，贷款完结");
        }
    }

    public List<FinanceRepayment> plan(Integer financeId, String userName) {
        requireOwn(financeId, userName);
        return financeMapper.listPlan(financeId);
    }

    public List<FinanceLog> logs(Integer financeId, String userName, String role, Integer bankId) {
        Finance finance = require(financeId);
        boolean allow = finance.getOwnName().equals(userName)
                || "admin".equals(role)
                || ("bank".equals(role) && bankId != null && bankId.equals(finance.getBankId()));
        if (!allow) {
            throw new BusinessException("申请不存在");
        }
        return financeMapper.listLogs(financeId);
    }

    /* ================= 银行端：受理 / 审批 / 放款 ================= */

    /** 归属校验：银行只能操作本行申请 */
    private Finance requireOwnBank(Integer financeId, Integer bankId) {
        Finance finance = require(financeId);
        if (bankId != null && !bankId.equals(finance.getBankId())) {
            throw new BusinessException("非本行申请，无权操作");
        }
        return finance;
    }

    /** 受理：0已提交 → 1审批中 */
    public void accept(Integer financeId, String operator, Integer bankId) {
        Finance finance = requireOwnBank(financeId, bankId);
        if (finance.getStatus() != 0) {
            throw new BusinessException("该申请不在待受理状态");
        }
        financeMapper.updateStatus(financeId, 1, finance.getRemark());
        log(financeId, "已受理", operator, "bank", "材料已接收，进入尽调审批");
    }

    /** 审批：1审批中 → 2待签约 / 4驳回（驳回必填原因） */
    public void approve(Integer financeId, boolean pass, String remark, String operator, Integer bankId) {
        Finance finance = requireOwnBank(financeId, bankId);
        if (finance.getStatus() != 1) {
            throw new BusinessException("请先受理该申请再审批");
        }
        if (!pass && (remark == null || remark.isBlank())) {
            throw new BusinessException("驳回必须填写原因");
        }
        financeMapper.updateStatus(financeId, pass ? 2 : 4, remark);
        if (pass) {
            log(financeId, "审批通过", operator, "bank", remark == null || remark.isBlank() ? "审批通过，等待农户签约" : remark);
        } else {
            log(financeId, "驳回", operator, "bank", remark);
        }
    }

    /** 放款：2待签约（须已签约）→ 3已放款，事务生成还款计划 */
    @Transactional(rollbackFor = Exception.class)
    public void loan(Integer financeId, String operator, Integer bankId) {
        Finance finance = requireOwnBank(financeId, bankId);
        if (finance.getStatus() != 2) {
            throw new BusinessException("该申请不在待放款状态");
        }
        if (finance.getSignStatus() == null || finance.getSignStatus() != 1) {
            throw new BusinessException("农户尚未完成线上签约，暂不能放款");
        }
        financeMapper.updateLoan(financeId);
        generatePlan(finance);
        log(financeId, "放款", operator, "bank",
                "放款 " + finance.getMoney().stripTrailingZeros().toPlainString() + " 元，生成 "
                        + finance.getRepayment() + " 期还款计划（" + finance.getRepayMethod() + "）");
    }

    /**
     * 生成还款计划（真实利息计算）
     * 等额本息：月供 M = P·r·(1+r)^n / ((1+r)^n - 1)，逐期拆分本息，末期调平
     * 按期付息到期还本：每期利息 = P·r，末期归还本金
     */
    private void generatePlan(Finance finance) {
        BigDecimal principal = finance.getMoney();
        int months = finance.getRepayment();
        BigDecimal monthRate = finance.getRate().divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        List<FinanceRepayment> terms = new ArrayList<>();

        if ("等额本息".equals(finance.getRepayMethod())) {
            BigDecimal pow = monthRate.add(BigDecimal.ONE).pow(months);
            BigDecimal monthPay = principal.multiply(monthRate).multiply(pow)
                    .divide(pow.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
            BigDecimal remain = principal;
            BigDecimal sumPrincipal = BigDecimal.ZERO;
            for (int i = 1; i <= months; i++) {
                BigDecimal interest = remain.multiply(monthRate).setScale(2, RoundingMode.HALF_UP);
                BigDecimal principalPart = i == months ? remain : monthPay.subtract(interest);
                if (i == months) {
                    principalPart = remain; // 末期调平
                }
                remain = remain.subtract(principalPart);
                terms.add(term(finance.getFinanceId(), i, principalPart, interest));
                sumPrincipal = sumPrincipal.add(principalPart);
            }
            // 尾差修正到最后一期
            BigDecimal diff = principal.subtract(sumPrincipal);
            if (diff.compareTo(BigDecimal.ZERO) != 0) {
                FinanceRepayment last = terms.get(months - 1);
                last.setPrincipal(last.getPrincipal().add(diff));
                last.setTotal(last.getPrincipal().add(last.getInterest()));
            }
        } else {
            // 按期付息到期还本
            for (int i = 1; i <= months; i++) {
                BigDecimal interest = principal.multiply(monthRate).setScale(2, RoundingMode.HALF_UP);
                BigDecimal principalPart = i == months ? principal : BigDecimal.ZERO;
                terms.add(term(finance.getFinanceId(), i, principalPart, interest));
            }
        }

        for (FinanceRepayment t : terms) {
            financeMapper.insertRepayment(t);
        }
    }

    private FinanceRepayment term(Integer financeId, int no, BigDecimal principal, BigDecimal interest) {
        FinanceRepayment t = new FinanceRepayment();
        t.setFinanceId(financeId);
        t.setTermNo(no);
        t.setDueDate(LocalDate.now().plusMonths(no));
        t.setPrincipal(principal);
        t.setInterest(interest);
        t.setTotal(principal.add(interest));
        return t;
    }

    /* ================= 管理员统计（只读） ================= */

    public Map<String, Object> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("totalLoans", financeMapper.countByStatus(3) + financeMapper.countByStatus(5));
        data.put("loanAmount", financeMapper.totalLoan());
        data.put("pending", financeMapper.countByStatus(0) + financeMapper.countByStatus(1));
        data.put("rejected", financeMapper.countByStatus(4));
        int total = 0;
        List<Map<String, Object>> dist = financeMapper.statusDistribution();
        for (Map<String, Object> d : dist) {
            total += ((Number) d.get("value")).intValue();
        }
        data.put("totalApplications", total);
        data.put("rejectRate", total == 0 ? 0
                : Math.round(financeMapper.countByStatus(4) * 1000.0 / total) / 10.0);
        data.put("bankDistribution", financeMapper.bankDistribution());
        data.put("statusDistribution", dist);
        return data;
    }

    /* ================= 查询 ================= */

    public List<Map<String, Object>> my(String userName) {
        return financeMapper.selectByUser(userName);
    }

    /** 银行端只看本行 */
    public List<Map<String, Object>> bankList(Integer bankId, Integer status) {
        return financeMapper.selectForBank(bankId, status);
    }

    /** 银行端查看还款计划：仅限本行申请 */
    public List<FinanceRepayment> bankPlan(Integer financeId, Integer bankId) {
        Finance finance = require(financeId);
        if (bankId != null && !bankId.equals(finance.getBankId())) {
            throw new BusinessException("申请不存在");
        }
        return financeMapper.listPlan(financeId);
    }

    /* ================= 内部 ================= */

    private Finance require(Integer financeId) {
        Finance finance = financeMapper.selectById(financeId);
        if (finance == null) {
            throw new BusinessException("申请不存在");
        }
        return finance;
    }

    private Finance requireOwn(Integer financeId, String userName) {
        Finance finance = require(financeId);
        if (!finance.getOwnName().equals(userName)) {
            throw new BusinessException("申请不存在");
        }
        return finance;
    }

    private void log(Integer financeId, String action, String operator, String role, String remark) {
        FinanceLog log = new FinanceLog();
        log.setFinanceId(financeId);
        log.setAction(action);
        log.setOperator(operator);
        log.setRole(role);
        log.setRemark(remark);
        financeMapper.insertLog(log);
    }
}
