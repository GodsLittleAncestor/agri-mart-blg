package com.qst.crop.module.nutrition;

import com.qst.crop.common.BusinessException;
import com.qst.crop.entity.FoodNutrition;
import com.qst.crop.entity.NutritionAdvice;
import com.qst.crop.mapper.NutritionMapper;
import com.qst.crop.mapper.TradeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * AI 膳食建议：先把订单换算成营养数值，再用规则生成建议文案
 * 数值全部来自营养库，不交给大模型计算
 */
@Service
@RequiredArgsConstructor
public class NutritionService {

    private final NutritionMapper nutritionMapper;
    private final TradeMapper tradeMapper;

    /** 每份按 500g 估算 */
    private static final BigDecimal GRAM_PER_COUNT = new BigDecimal("500");

    public NutritionAdvice analyse(Integer purchaseId, String userName) {
        NutritionAdvice exist = nutritionMapper.byPurchase(purchaseId);
        if (exist != null) {
            return exist;
        }
        var purchase = tradeMapper.getPurchase(purchaseId);
        if (purchase == null || !purchase.getOwnName().equals(userName)) {
            throw new BusinessException("订单不存在");
        }
        List<Map<String, Object>> details = tradeMapper.listDetail(purchaseId);
        List<FoodNutrition> foods = nutritionMapper.allFoods();

        BigDecimal energy = BigDecimal.ZERO;
        BigDecimal protein = BigDecimal.ZERO;
        BigDecimal fiber = BigDecimal.ZERO;
        BigDecimal vegGram = BigDecimal.ZERO;
        Set<String> varieties = new HashSet<>();

        for (Map<String, Object> detail : details) {
            String title = String.valueOf(detail.get("title"));
            int count = Integer.parseInt(String.valueOf(detail.get("count")));
            FoodNutrition food = matchFood(title, foods);
            if (food == null) {
                continue;
            }
            BigDecimal gram = GRAM_PER_COUNT.multiply(BigDecimal.valueOf(count));
            BigDecimal ratio = gram.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
            energy = energy.add(food.getEnergy().multiply(ratio));
            protein = protein.add(food.getProtein().multiply(ratio));
            fiber = fiber.add(food.getFiber().multiply(ratio));
            vegGram = vegGram.add(gram);
            varieties.add(food.getFoodName());
        }

        NutritionAdvice advice = new NutritionAdvice();
        advice.setUserName(userName);
        advice.setPurchaseId(purchaseId);
        advice.setEnergy(energy.setScale(1, RoundingMode.HALF_UP));
        advice.setProtein(protein.setScale(1, RoundingMode.HALF_UP));
        advice.setFiber(fiber.setScale(1, RoundingMode.HALF_UP));
        advice.setVegGram(vegGram);
        advice.setVarietyCount(varieties.size());
        advice.setAdviceText(buildAdvice(advice));
        nutritionMapper.insertAdvice(advice);
        return advice;
    }

    /** 商品标题 -> 食材，简单包含匹配 */
    private FoodNutrition matchFood(String title, List<FoodNutrition> foods) {
        for (FoodNutrition food : foods) {
            if (title.contains(food.getFoodName())) {
                return food;
            }
            if (food.getAlias() != null && !food.getAlias().isBlank()) {
                for (String alias : food.getAlias().split(",")) {
                    if (!alias.isBlank() && title.contains(alias.trim())) {
                        return food;
                    }
                }
            }
        }
        return null;
    }

    /** 规则生成建议，不出现疗效表述 */
    private String buildAdvice(NutritionAdvice advice) {
        List<String> tips = new ArrayList<>();
        if (advice.getVegGram().doubleValue() < 300) {
            tips.add("这一单蔬果约 " + advice.getVegGram().intValue() + " 克，低于膳食指南建议的 300-500 克，下一单可以补一份绿叶菜。");
        } else {
            tips.add("蔬果量约 " + advice.getVegGram().intValue() + " 克，落在膳食指南建议的范围内。");
        }
        if (advice.getVarietyCount() < 3) {
            tips.add("食材种类偏少，建议搭配 2-3 种不同品类，膳食更均衡。");
        }
        if (advice.getProtein().doubleValue() < 30) {
            tips.add("蛋白质约 " + advice.getProtein() + " 克，可以再加一份豆制品或鸡蛋。");
        }
        tips.add("以上为按食材营养库估算的参考值，不构成医疗或营养诊断建议。");
        return String.join(" ", tips);
    }

    public List<NutritionAdvice> history(String userName) {
        return nutritionMapper.byUser(userName);
    }
}
