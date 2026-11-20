package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 农户资质与主页档案
 */
@Data
public class FarmerProfile {

    private String farmerName;
    private String realName;
    private String phone;
    private String origin;
    private BigDecimal landArea;
    private String cropCategory;
    private Integer years;
    private BigDecimal annualOutput;
    private String assets;
    private Integer insurance;
    private BigDecimal debt;
    private String level;
    private Integer levelScore;
    private String levelReason;
    private String coverImg;
    private String bio;
    /** 0未提交 1待审 2通过 3驳回 */
    private Integer certStatus;
    private String auditRemark;
    /** 认证材料图片URL列表（JSON数组）：身份证、土地承包合同、保单等 */
    private String materials;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
