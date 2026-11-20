package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 贷款流程日志（时间线）
 */
@Data
public class FinanceLog {

    private Integer logId;

    private Integer financeId;

    /** 动作：提交申请/已受理/审批通过/驳回/签约确认/放款/还款/结清/撤回 */
    private String action;

    private String operator;

    /** farmer / bank / admin */
    private String role;

    private String remark;

    private LocalDateTime createTime;
}
