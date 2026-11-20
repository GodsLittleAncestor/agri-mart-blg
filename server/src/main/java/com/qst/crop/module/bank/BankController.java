package com.qst.crop.module.bank;

import com.qst.crop.common.Result;
import com.qst.crop.module.finance.FinanceService;
import com.qst.crop.security.LoginUser;
import com.qst.crop.security.RequireRole;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 银行端业务：只看本行申请，全权负责审批链
 * 受理（0→1）→ 审批（1→2 通过 / 4 驳回）→ 放款（2→3，生成还款计划）
 */
@RestController
@RequestMapping("/api/bank")
@RequiredArgsConstructor
@RequireRole({"bank"})
public class BankController {

    private final FinanceService financeService;

    @GetMapping("/applications")
    public Result<List<Map<String, Object>>> applications(@RequestParam(required = false) Integer status) {
        LoginUser user = UserContext.require();
        return Result.ok(financeService.bankList(user.getBankId(), status));
    }

    /** 受理 */
    @PostMapping("/accept")
    public Result<Void> accept(@RequestBody Map<String, Object> body) {
        LoginUser user = UserContext.require();
        financeService.accept(id(body), user.getRealName(), user.getBankId());
        return Result.ok("已受理", null);
    }

    /** 审批：通过进入待签约，驳回必填原因 */
    @PostMapping("/approve")
    public Result<Void> approve(@RequestBody Map<String, Object> body) {
        LoginUser user = UserContext.require();
        boolean pass = Boolean.parseBoolean(String.valueOf(body.getOrDefault("pass", true)));
        String remark = body.get("remark") == null ? null : String.valueOf(body.get("remark"));
        financeService.approve(id(body), pass, remark, user.getRealName(), user.getBankId());
        return Result.ok(pass ? "已通过" : "已驳回", null);
    }

    /** 放款：须农户已签约 */
    @PostMapping("/loan")
    public Result<Void> loan(@RequestBody Map<String, Object> body) {
        LoginUser user = UserContext.require();
        financeService.loan(id(body), user.getRealName(), user.getBankId());
        return Result.ok("已放款", null);
    }

    /** 还款计划：仅限本行申请 */
    @GetMapping("/{financeId}/plan")
    public Result<?> plan(@PathVariable Integer financeId) {
        LoginUser user = UserContext.require();
        return Result.ok(financeService.bankPlan(financeId, user.getBankId()));
    }

    private Integer id(Map<String, Object> body) {
        return Integer.valueOf(String.valueOf(body.get("financeId")));
    }
}
