package com.qst.crop.module.finance;

import com.qst.crop.common.BusinessException;
import com.qst.crop.entity.Bank;
import com.qst.crop.entity.FarmerProfile;
import com.qst.crop.entity.Finance;
import com.qst.crop.mapper.BankMapper;
import com.qst.crop.mapper.FarmerProfileMapper;
import com.qst.crop.mapper.FinanceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 助农金融：产品目录、申请、审批
 */
@Service
@RequiredArgsConstructor
public class FinanceService {

    private final FinanceMapper financeMapper;
    private final BankMapper bankMapper;
    private final FarmerProfileMapper farmerMapper;

    public List<Bank> products() {
        return bankMapper.selectAll();
    }

    public Integer apply(Finance finance, String userName) {
        Bank bank = bankMapper.selectById(finance.getBankId());
        if (bank == null) {
            throw new BusinessException("贷款产品不存在");
        }
        FarmerProfile profile = farmerMapper.selectByFarmerName(userName);
        if (profile == null || profile.getCertStatus() == null || profile.getCertStatus() != 2) {
            throw new BusinessException("请先完成农户认证，认证通过后才能申请贷款");
        }
        if (finance.getMoney() == null || finance.getMoney().doubleValue() <= 0) {
            finance.setMoney(bank.getMoney());
        }
        if (finance.getMoney().compareTo(bank.getMoney()) > 0) {
            throw new BusinessException("申请金额不能超过产品额度 " + bank.getMoney() + " 元");
        }
        finance.setOwnName(userName);
        finance.setRate(bank.getRate());
        if (finance.getRepayment() == null) {
            finance.setRepayment(bank.getRepayment());
        }
        financeMapper.insert(finance);
        return finance.getFinanceId();
    }

    public List<Map<String, Object>> my(String userName) {
        return financeMapper.selectByUser(userName);
    }

    public List<Map<String, Object>> bankList(Integer bankId, Integer status) {
        return financeMapper.selectForBank(bankId, status);
    }

    public void approve(Integer financeId, boolean pass, String remark) {
        Finance finance = financeMapper.selectById(financeId);
        if (finance == null) {
            throw new BusinessException("申请不存在");
        }
        if (!pass && (remark == null || remark.isBlank())) {
            throw new BusinessException("驳回必须填写原因");
        }
        financeMapper.updateStatus(financeId, pass ? 1 : 4, remark);
    }

    public void loan(Integer financeId) {
        financeMapper.updateStatus(financeId, 3, "已放款");
    }

    public void repay(Integer financeId, String userName) {
        Finance finance = financeMapper.selectById(financeId);
        if (finance == null || !finance.getOwnName().equals(userName)) {
            throw new BusinessException("申请不存在");
        }
        financeMapper.updateStatus(financeId, 5, "已结清");
    }
}
