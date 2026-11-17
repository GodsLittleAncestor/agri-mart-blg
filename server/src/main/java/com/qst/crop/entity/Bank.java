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

    private String introduce;

    private String bankPhone;

    /** 额度 */
    private BigDecimal money;

    /** 利率 */
    private BigDecimal rate;

    /** 期限（月） */
    private Integer repayment;
}
