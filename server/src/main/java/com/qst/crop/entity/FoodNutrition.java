package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 食材营养
 */
@Data
public class FoodNutrition {

    private Integer foodId;

    private String foodName;

    private String alias;

    private BigDecimal energy;

    private BigDecimal protein;

    private BigDecimal fat;

    private BigDecimal carb;

    private BigDecimal fiber;

    private BigDecimal vc;

    private BigDecimal calcium;

    private BigDecimal iron;

    private String source;
}
