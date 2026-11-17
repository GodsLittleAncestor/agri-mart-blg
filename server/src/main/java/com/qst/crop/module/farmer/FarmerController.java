package com.qst.crop.module.farmer;

import com.qst.crop.common.Result;
import com.qst.crop.entity.Bank;
import com.qst.crop.entity.FarmerProfile;
import com.qst.crop.security.RequireRole;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 农户资质与主页
 */
@RestController
@RequestMapping("/api/farmer")
@RequiredArgsConstructor
public class FarmerController {

    private final FarmerService farmerService;

    /** 公开：评级规则 */
    @GetMapping("/rules")
    public Result<List<Map<String, Object>>> rules() {
        return Result.ok(farmerService.rules());
    }

    /** 公开：农户主页 */
    @GetMapping("/home/{farmerName}")
    public Result<Map<String, Object>> home(@PathVariable String farmerName) {
        return Result.ok(farmerService.home(farmerName));
    }

    /** 农户：保存经营档案并评级 */
    @PostMapping("/profile")
    public Result<FarmerProfile> save(@RequestBody FarmerProfile profile) {
        return Result.ok("档案已提交，等待平台认证", farmerService.save(profile, UserContext.userName()));
    }

    /** 农户：我的档案 */
    @GetMapping("/profile")
    public Result<FarmerProfile> my() {
        return Result.ok(farmerService.get(UserContext.userName()));
    }

    /** 农户：贷款产品推荐 */
    @GetMapping("/recommend")
    public Result<List<Bank>> recommend() {
        return Result.ok(farmerService.recommend(UserContext.userName()));
    }

    /** 管理员：待认证列表 */
    @RequireRole({"admin"})
    @GetMapping("/pending")
    public Result<List<FarmerProfile>> pending() {
        return Result.ok(farmerService.pending());
    }

    /** 管理员：认证审核 */
    @RequireRole({"admin"})
    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody Map<String, Object> body) {
        String farmerName = String.valueOf(body.get("farmerName"));
        boolean pass = Boolean.parseBoolean(String.valueOf(body.getOrDefault("pass", true)));
        String remark = body.get("remark") == null ? null : String.valueOf(body.get("remark"));
        farmerService.audit(farmerName, pass, remark);
        return Result.ok(pass ? "已通过" : "已驳回", null);
    }
}
