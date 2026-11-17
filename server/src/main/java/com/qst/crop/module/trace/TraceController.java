package com.qst.crop.module.trace;

import com.qst.crop.common.Result;
import com.qst.crop.entity.TraceBatch;
import com.qst.crop.entity.TraceNode;
import com.qst.crop.security.RequireRole;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 产地溯源：商品详情查看 + 农户录入 + 管理员审核
 */
@RestController
@RequestMapping("/api/trace")
@RequiredArgsConstructor
public class TraceController {

    private final TraceService traceService;

    /** 公开：按批次号查看 */
    @GetMapping("/view/{batchNo}")
    public Result<Map<String, Object>> view(@PathVariable String batchNo) {
        return Result.ok(traceService.view(batchNo));
    }

    /** 公开：商品详情页溯源摘要 */
    @GetMapping("/summary/{orderId}")
    public Result<Map<String, Object>> summary(@PathVariable Integer orderId) {
        return Result.ok(traceService.summary(orderId));
    }

    /** 农户：我的批次 */
    @GetMapping("/my")
    public Result<List<TraceBatch>> my() {
        return Result.ok(traceService.myBatches(UserContext.userName()));
    }

    /** 农户：批次详情（含节点） */
    @GetMapping("/batch/{batchId}")
    public Result<Map<String, Object>> batch(@PathVariable Integer batchId) {
        return Result.ok(traceService.batchDetail(batchId));
    }

    /** 农户：建批次 */
    @PostMapping("/batch")
    public Result<Integer> create(@RequestBody TraceBatch batch) {
        return Result.ok("批次已创建", traceService.createBatch(batch, UserContext.userName()));
    }

    /** 农户：修改批次 */
    @PutMapping("/batch")
    public Result<Void> update(@RequestBody TraceBatch batch) {
        traceService.updateBatch(batch, UserContext.userName());
        return Result.ok();
    }

    /** 农户：新增节点 */
    @PostMapping("/node")
    public Result<Integer> addNode(@RequestBody TraceNode node) {
        return Result.ok("节点已保存", traceService.addNode(node, UserContext.userName()));
    }

    /** 农户：提交审核 */
    @PostMapping("/batch/{batchId}/submit")
    public Result<Void> submit(@PathVariable Integer batchId) {
        traceService.submit(batchId, UserContext.userName());
        return Result.ok("已提交，等待平台审核", null);
    }

    /** 管理员：待审核列表 */
    @RequireRole({"admin"})
    @GetMapping("/pending")
    public Result<List<TraceBatch>> pending() {
        return Result.ok(traceService.pending());
    }

    /** 管理员：审核 */
    @RequireRole({"admin"})
    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody Map<String, Object> body) {
        Integer batchId = Integer.valueOf(String.valueOf(body.get("batchId")));
        boolean pass = Boolean.parseBoolean(String.valueOf(body.getOrDefault("pass", true)));
        String remark = body.get("remark") == null ? null : String.valueOf(body.get("remark"));
        traceService.audit(batchId, pass, remark);
        return Result.ok(pass ? "已通过" : "已驳回", null);
    }
}
