package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

/**
 * 溯源批次
 */
@Data
public class TraceBatch {

    private Integer batchId;

    /** 批次号 */
    private String batchNo;

    /** 关联销售单 */
    private Integer orderId;

    /** 农户 */
    private String farmerName;

    /** 商品名 */
    private String productName;

    /** 品类 */
    private String category;

    /** 产地 */
    private String origin;

    /** 经度 */
    private BigDecimal lng;

    /** 纬度 */
    private BigDecimal lat;

    /** 海拔 */
    private Integer altitude;

    /** 年均温 */
    private BigDecimal avgTemp;

    /** 年降水 */
    private Integer rainfall;

    /** 无霜期 */
    private Integer frostDays;

    /** 气候结论 */
    private String climateNote;

    /** 产地故事 */
    private String story;

    /** 采收日期 */
    private LocalDate produceDate;

    /** 保质期 */
    private Integer shelfLife;

    /** 0草稿 1待审 2通过 3驳回 */
    private Integer status;

    private String auditRemark;

    private LocalDateTime submitTime;

    private LocalDateTime auditTime;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
