package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 营养建议记录
 */
@Data
public class NutritionAdvice {

    private Integer adviceId;

    private String userName;

    private Integer purchaseId;

    private BigDecimal energy;

    private BigDecimal protein;

    private BigDecimal fiber;

    private BigDecimal vegGram;

    private Integer varietyCount;

    private String adviceText;

    private LocalDateTime createTime;
}
