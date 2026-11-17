package com.qst.crop.module.nutrition;

import com.qst.crop.common.Result;
import com.qst.crop.entity.NutritionAdvice;
import com.qst.crop.security.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nutrition")
@RequiredArgsConstructor
public class NutritionController {

    private final NutritionService nutritionService;

    /** 订单完成后生成营养卡片 */
    @GetMapping("/advice/{purchaseId}")
    public Result<NutritionAdvice> advice(@PathVariable Integer purchaseId) {
        return Result.ok(nutritionService.analyse(purchaseId, UserContext.userName()));
    }

    @GetMapping("/history")
    public Result<List<NutritionAdvice>> history() {
        return Result.ok(nutritionService.history(UserContext.userName()));
    }
}
