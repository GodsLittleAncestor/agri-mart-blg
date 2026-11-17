package com.qst.crop.module.finance;

import com.qst.crop.common.Result;
import com.qst.crop.entity.Bank;
import com.qst.crop.entity.Finance;
import com.qst.crop.security.RequireRole;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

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

    /** 农户：提交申请 */
    @PostMapping("/apply")
    public Result<Integer> apply(@RequestBody Finance finance) {
        return Result.ok("申请已提交，等待银行审批", financeService.apply(finance, UserContext.userName()));
    }

    /** 农户：我的申请 */
    @GetMapping("/my")
    public Result<List<Map<String, Object>>> my() {
        return Result.ok(financeService.my(UserContext.userName()));
    }

    /** 银行/管理员：申请列表 */
    @RequireRole({"admin"})
    @GetMapping("/list")
    public Result<List<Map<String, Object>>> list(@RequestParam(required = false) Integer bankId,
                                                  @RequestParam(required = false) Integer status) {
        return Result.ok(financeService.bankList(bankId, status));
    }

    /** 银行/管理员：审批 */
    @RequireRole({"admin"})
    @PostMapping("/approve")
    public Result<Void> approve(@RequestBody Map<String, Object> body) {
        financeService.approve(Integer.valueOf(String.valueOf(body.get("financeId"))),
                Boolean.parseBoolean(String.valueOf(body.getOrDefault("pass", true))),
                body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        return Result.ok("审批完成", null);
    }
}
