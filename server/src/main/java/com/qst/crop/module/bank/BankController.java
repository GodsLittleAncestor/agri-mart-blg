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
 * 银行端业务：只看本行申请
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

    @PostMapping("/approve")
    public Result<Void> approve(@RequestBody Map<String, Object> body) {
        Integer financeId = Integer.valueOf(String.valueOf(body.get("financeId")));
        boolean pass = Boolean.parseBoolean(String.valueOf(body.getOrDefault("pass", true)));
        String remark = body.get("remark") == null ? null : String.valueOf(body.get("remark"));
        financeService.approve(financeId, pass, remark);
        return Result.ok(pass ? "已通过" : "已驳回", null);
    }

    @PostMapping("/loan")
    public Result<Void> loan(@RequestBody Map<String, Object> body) {
        financeService.loan(Integer.valueOf(String.valueOf(body.get("financeId"))));
        return Result.ok("已放款", null);
    }
}
