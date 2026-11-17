package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 购物车
 */
@Data
public class ShoppingCart {

    private Integer shoppingId;

    private Integer orderId;

    private Integer count;

    private String ownName;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
