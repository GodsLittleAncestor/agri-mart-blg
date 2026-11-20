package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * AI 膳食食材知识库（标准固定字段，支持增量覆盖更新）
 */
@Data
public class AiFoodKb {

    private Integer kbId;

    private String foodName;

    private String alias;

    /** 产地参考 */
    private String origin;

    /** 上市时令（几月到几月） */
    private String season;

    /** 热量 kcal/100g */
    private BigDecimal energy;

    /** 蛋白质 g/100g */
    private BigDecimal protein;

    /** 碳水 g/100g */
    private BigDecimal carb;

    /** 脂肪 g/100g */
    private BigDecimal fat;

    /** 适合膳食场景 */
    private String scenes;

    /** 禁忌与过敏提醒 */
    private String taboo;

    /** 保鲜储存方法 */
    private String storage;

    /** 基础种植要点 */
    private String planting;

    /** 商城商品标记 0未上架 1已上架 */
    private Integer onSale;

    /** 数据来源 seed自建/deepseek */
    private String source;
}
