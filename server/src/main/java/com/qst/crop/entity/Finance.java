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

    /** 0已提交 1审批中 2待签约 3已放款·还款中 4已驳回 5已结清 6已取消 */
    private Integer status;

    private String remark;

    private BigDecimal money;

    private BigDecimal rate;

    private Integer repayment;

    /** 借款用途 */
    private String purpose;

    /** 还款方式：等额本息 / 按期付息到期还本 */
    private String repayMethod;

    /** 申请时资质等级快照 */
    private String levelSnapshot;

    /** 0未签约 1已签约 */
    private Integer signStatus;

    private java.time.LocalDateTime signTime;

    private String contractNo;

    private java.time.LocalDateTime loanTime;

    private String fileInfo;

    /** 申请材料图片（JSON：{"身份证复印件":["/upload/..."], ...}） */
    private String materialImgs;

    /** 紧急联系人 1 */
    private String combinationName1;
    private String combinationPhone1;
    private String combinationIdnum1;

    /** 紧急联系人 2 */
    private String combinationName2;
    private String combinationPhone2;
    private String combinationIdnum2;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
