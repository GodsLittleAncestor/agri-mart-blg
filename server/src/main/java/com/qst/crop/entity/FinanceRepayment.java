package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 还款计划（分期）
 */
@Data
public class FinanceRepayment {

    private Integer id;

    private Integer financeId;

    /** 期数，从 1 开始 */
    private Integer termNo;

    /** 应还日 */
    private LocalDate dueDate;

    /** 应还本金 */
    private BigDecimal principal;

    /** 应还利息 */
    private BigDecimal interest;

    /** 应还总额 */
    private BigDecimal total;

    /** 0未还 1已还 */
    private Integer status;

    /** 实还时间 */
    private LocalDateTime payTime;
}
