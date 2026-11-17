package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 时令预定单
 */
@Data
public class PresaleOrder {

    private Integer presaleId;

    /** 预定单号 */
    private String presaleNo;

    /** 档期 */
    private Integer slotId;

    /** 预定人 */
    private String userName;

    /** 份数 */
    private Integer count;

    /** 单价 */
    private BigDecimal unitPrice;

    /** 总价 */
    private BigDecimal totalAmount;

    /** 定金 */
    private BigDecimal depositAmount;

    /** 尾款 */
    private BigDecimal balanceAmount;

    /** 0待定金 1已定金 2已尾款 3已关闭 */
    private Integer payStatus;

    /** 0未发货 1已发货 2已签收 */
    private Integer shipStatus;

    private String address;

    /** 转正式订单后回填 */
    private Integer orderId;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
