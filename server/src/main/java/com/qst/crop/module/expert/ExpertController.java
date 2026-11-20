package com.qst.crop.module.expert;

import com.qst.crop.common.Result;
import com.qst.crop.entity.ExpertCert;
import com.qst.crop.entity.ExpertProfile;
import com.qst.crop.mapper.ExpertProfileMapper;
import com.qst.crop.security.RequireRole;
import com.qst.crop.security.UserContext;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** 专家名片：小融助手页展示，公开可访问；专家认证：登录用户提交，管理员审核 */
@RestController
@RequestMapping("/api/expert")
public class ExpertController {

    private final ExpertProfileMapper mapper;
    private final ExpertCertService certService;

    public ExpertController(ExpertProfileMapper mapper, ExpertCertService certService) {
        this.mapper = mapper;
        this.certService = certService;
    }

    @GetMapping("/list")
    public Result<List<ExpertProfile>> list() {
        return Result.ok(mapper.selectAll());
    }

    /** 用户：提交/重新提交专家认证 */
    @PostMapping("/cert/submit")
    public Result<Void> submit(@RequestBody ExpertCert cert) {
        certService.submit(cert, UserContext.userName());
        return Result.ok("认证已提交，等待管理员审核", null);
    }

    /** 用户：查询自己的认证状态 */
    @GetMapping("/cert/my")
    public Result<ExpertCert> my() {
        return Result.ok(certService.my(UserContext.userName()));
    }

    /** 管理员：待审核列表 */
    @RequireRole({"admin"})
    @GetMapping("/cert/pending")
    public Result<List<ExpertCert>> pending() {
        return Result.ok(certService.pending());
    }

    /** 管理员：审核 */
    @RequireRole({"admin"})
    @PostMapping("/cert/audit")
    public Result<Void> audit(@RequestBody Map<String, Object> body) {
        certService.audit(String.valueOf(body.get("userName")),
                Boolean.parseBoolean(String.valueOf(body.get("pass"))),
                body.get("remark") == null ? null : String.valueOf(body.get("remark")));
        return Result.ok("审核完成", null);
    }
}
