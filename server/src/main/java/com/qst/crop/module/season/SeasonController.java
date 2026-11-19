package com.qst.crop.module.season;

import com.qst.crop.common.Result;
import com.qst.crop.entity.PresaleOrder;
import com.qst.crop.entity.SeasonSlot;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 时令预定：日历、档期、定金与尾款
 */
@RestController
@RequestMapping("/api/season")
@RequiredArgsConstructor
public class SeasonController {

    private final SeasonService seasonService;

    /** 公开：时令日历 */
    @GetMapping("/calendar")
    public Result<List<Map<String, Object>>> calendar() {
        return Result.ok(seasonService.calendar());
    }

    /** 公开：档期详情 */
    @GetMapping("/detail/{slotId}")
    public Result<Map<String, Object>> detail(@PathVariable Integer slotId) {
        return Result.ok(seasonService.detail(slotId));
    }

    /** 农户：创建档期 */
    @PostMapping("/slot")
    public Result<Integer> create(@RequestBody SeasonSlot slot) {
        return Result.ok("已提交审核", seasonService.create(slot, UserContext.userName()));
    }

    /** 农户：修改档期 */
    @PutMapping("/slot")
    public Result<Void> update(@RequestBody SeasonSlot slot) {
        seasonService.update(slot, UserContext.userName());
        return Result.ok();
    }

    /** 农户：我的档期 */
    @GetMapping("/my-slots")
    public Result<List<SeasonSlot>> mySlots() {
        return Result.ok(seasonService.mySlots(UserContext.userName()));
    }

    /** 管理员：待审核档期 */
    @com.qst.crop.security.RequireRole({"admin"})
    @GetMapping("/pending")
    public Result<List<SeasonSlot>> pending() {
        return Result.ok(seasonService.pending());
    }

    /** 用户：预定下单 */
    @PostMapping("/presale")
    public Result<PresaleOrder> presale(@RequestBody Map<String, Object> body) {
        Integer slotId = Integer.valueOf(String.valueOf(body.get("slotId")));
        Integer count = Integer.valueOf(String.valueOf(body.getOrDefault("count", 1)));
        String address = body.get("address") == null ? null : String.valueOf(body.get("address"));
        return Result.ok("预定成功，请支付定金", seasonService.presale(slotId, count, UserContext.userName(), address));
    }

    /** 用户：支付定金 */
    @PostMapping("/presale/{presaleId}/deposit")
    public Result<Void> payDeposit(@PathVariable Integer presaleId) {
        seasonService.payDeposit(presaleId, UserContext.userName());
        return Result.ok("定金支付成功", null);
    }

    /** 用户：支付尾款并转正式订单 */
    @PostMapping("/presale/{presaleId}/balance")
    public Result<Integer> payBalance(@PathVariable Integer presaleId) {
        return Result.ok("尾款结清，已生成正式订单", seasonService.payBalance(presaleId, UserContext.userName()));
    }

    /** 管理员：档期审核 */
    @com.qst.crop.security.RequireRole({"admin"})
    @PostMapping("/audit")
    public Result<Void> audit(@RequestBody Map<String, Object> body) {
        Integer slotId = Integer.valueOf(String.valueOf(body.get("slotId")));
        boolean pass = Boolean.parseBoolean(String.valueOf(body.getOrDefault("pass", true)));
        String remark = body.get("remark") == null ? null : String.valueOf(body.get("remark"));
        seasonService.audit(slotId, pass, remark);
        return Result.ok(pass ? "已通过" : "已驳回", null);
    }

    /** 用户：我的预定 */
    @GetMapping("/my")
    public Result<List<PresaleOrder>> my() {
        return Result.ok(seasonService.myPresales(UserContext.userName()));
    }
}
