package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 时令档期
 */
@Data
public class SeasonSlot {

    private Integer slotId;

    /** 档期编号 */
    private String slotNo;

    /** 农产品名称 */
    private String productName;

    /** 品类 */
    private String category;

    /** 产地 */
    private String origin;

    /** 关联销售单 */
    private Integer orderId;

    /** 开订日 */
    private LocalDateTime slotOpen;

    /** 截止日 */
    private LocalDateTime slotClose;

    /** 上市日 */
    private LocalDateTime shipStart;

    /** 放量上限 */
    private Integer quota;

    /** 已定金份数 */
    private Integer sold;

    /** 定金比例 */
    private BigDecimal depositRate;

    /** 参考单价 */
    private BigDecimal priceRef;

    /** 单位 */
    private String unit;

    /** 农户 */
    private String farmerName;

    /** 档期说明 */
    private String remark;

    /** 0草稿 1待审 2在售 3售罄 4已上市 5已关闭 */
    private Integer status;

    private String auditRemark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
