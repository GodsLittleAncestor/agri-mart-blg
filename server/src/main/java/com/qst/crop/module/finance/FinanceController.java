package com.qst.crop.module.finance;

import com.qst.crop.common.Result;
import com.qst.crop.entity.Bank;
import com.qst.crop.entity.Finance;
import com.qst.crop.entity.FinanceLog;
import com.qst.crop.entity.FinanceRepayment;
import com.qst.crop.security.RequireRole;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 助农金融：产品目录、农户申请与贷后、管理员只读统计
 * 审批全部走银行端 /api/bank/**，管理员不参与审批
 */
@RestController
@RequestMapping("/api/finance")
@RequiredArgsConstructor
public class FinanceController {

    private final FinanceService financeService;

    /** 公开：贷款产品 */
    @GetMapping("/products")
    public Result<List<Bank>> products() {
        return Result.ok(financeService.products());
    }

    /** 农户：授信概览（等级/额度/折扣/可申请产品） */
    @GetMapping("/credit-summary")
    public Result<Map<String, Object>> creditSummary() {
        return Result.ok(financeService.creditSummary(UserContext.userName()));
    }

    /** 农户：五步向导提交申请 */
    @PostMapping("/apply")
    public Result<Integer> apply(@RequestBody Finance finance) {
        return Result.ok("申请已提交，等待银行受理", financeService.apply(finance, UserContext.userName()));
    }

    /** 农户：我的申请 */
    @GetMapping("/my")
    public Result<List<Map<String, Object>>> my() {
        return Result.ok(financeService.my(UserContext.userName()));
    }

    /** 农户：撤回（仅已提交待受理） */
    @PostMapping("/cancel")
    public Result<Void> cancel(@RequestBody Map<String, Object> body) {
        financeService.cancel(id(body), UserContext.userName());
        return Result.ok("已撤回", null);
    }

    /** 农户：签约确认 */
    @PostMapping("/sign")
    public Result<Void> sign(@RequestBody Map<String, Object> body) {
        financeService.sign(id(body), UserContext.userName());
        return Result.ok("签约成功，等待银行放款", null);
    }

    /** 农户：还款（repaymentId 为空则一键结清） */
    @PostMapping("/repay")
    public Result<Void> repay(@RequestBody Map<String, Object> body) {
        Integer repaymentId = body.get("repaymentId") == null ? null
                : Integer.valueOf(String.valueOf(body.get("repaymentId")));
        financeService.repay(id(body), UserContext.userName(), repaymentId);
        return Result.ok("还款成功", null);
    }

    /** 农户：还款计划 */
    @GetMapping("/{financeId}/plan")
    public Result<List<FinanceRepayment>> plan(@PathVariable Integer financeId) {
        return Result.ok(financeService.plan(financeId, UserContext.userName()));
    }

    /** 农户/银行：流程时间线 */
    @GetMapping("/{financeId}/logs")
    public Result<List<FinanceLog>> logs(@PathVariable Integer financeId) {
        return Result.ok(financeService.logs(financeId, UserContext.userName(), UserContext.role(),
                UserContext.require().getBankId()));
    }

    /** 管理员：只读列表（无审批） */
    @RequireRole({"admin"})
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list() {
        return Result.ok(financeService.bankList(null, null));
    }

    /** 管理员：金融统计（只读） */
    @RequireRole({"admin"})
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(financeService.stats());
    }

    private Integer id(Map<String, Object> body) {
        return Integer.valueOf(String.valueOf(body.get("financeId")));
    }
}
