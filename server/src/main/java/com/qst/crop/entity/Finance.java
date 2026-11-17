package com.qst.crop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 贷款申请
 */
@Data
public class Finance {

    private Integer financeId;

    private Integer bankId;

    private String ownName;

    private String realName;

    private String phone;

    private String idNum;

    /** 0待审 1通过 2放款中 3已放款 4驳回 */
    private Integer status;

    private String remark;

    private BigDecimal money;

    private BigDecimal rate;

    private Integer repayment;

    private String fileInfo;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
