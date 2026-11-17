package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 采购单
 */
@Data
public class Purchase {

    private Integer purchaseId;

    private String ownName;

    private Integer purchaseType;

    private BigDecimal totalPrice;

    private String address;

    /** 0待付款 1待发货 2完成 */
    private Integer purchaseStatus;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
