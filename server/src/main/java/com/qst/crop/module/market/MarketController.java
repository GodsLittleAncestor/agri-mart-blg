package com.qst.crop.module.market;

import com.qst.crop.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 行情与智能（公开接口）
 */
@RestController
@RequestMapping("/api/market")
@RequiredArgsConstructor
public class MarketController {

    private final MarketService marketService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.ok(marketService.overview());
    }

    @GetMapping("/crops")
    public Result<List<Map<String, Object>>> crops() {
        return Result.ok(marketService.crops());
    }

    @GetMapping("/trend")
    public Result<Map<String, Object>> trend(@RequestParam String crop,
                                             @RequestParam(required = false) Integer months,
                                             @RequestParam(required = false) String granularity) {
        return Result.ok(marketService.trend(crop, months, granularity));
    }

    @GetMapping("/forecast")
    public Result<Map<String, Object>> forecast(@RequestParam String crop) {
        return Result.ok(marketService.forecast(crop));
    }
}
