package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 采购明细
 */
@Data
public class PurchaseDetail {

    private Integer detailId;

    private Integer purchaseId;

    private Integer orderId;

    private BigDecimal uninPrice;

    private BigDecimal sumPrice;

    private Integer count;
}
