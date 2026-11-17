package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品/订单（type=1 销售单，type=2 需求单）
 */
@Data
public class Order {

    /** 订单 id */
    private Integer orderId;

    /** 标题 */
    private String title;

    /** 价格 */
    private BigDecimal price;

    /** 描述 */
    private String content;

    /** 0待合作 1待发货 2完成 3完成未评价 */
    private Integer orderStatus;

    /** 1 销售单 2 需求单 */
    private String type;

    /** 图片 */
    private String picture;

    /** 发起人 */
    private String ownName;

    /** 合作人 */
    private String cooperationName;

    /** 收货地址 */
    private String address;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
