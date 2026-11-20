package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 银行与贷款产品
 */
@Data
public class Bank {

    private Integer bankId;

    private String bankName;

    /** 产品名，如 惠农e贷 */
    private String productName;

    private String introduce;

    private String bankPhone;

    /** 额度 */
    private BigDecimal money;

    /** 年化利率（%） */
    private BigDecimal rate;

    /** 期限（月） */
    private Integer repayment;

    /** 最低资质等级门槛 A/B/C */
    private String minLevel;

    /** 担保方式 */
    private String guarantee;

    /** 面向人群 */
    private String target;

    /** 申请条件 */
    private String applyCondition;

    /** 可选期限(月)，逗号分隔 */
    private String termOptions;
}
