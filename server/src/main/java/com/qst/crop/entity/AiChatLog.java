package com.qst.crop.entity;

import lombok.Data;

import java.util.Date;

/**
 * AI 膳食对话记录
 */
@Data
public class AiChatLog {

    private Integer logId;

    private String userName;

    private String question;

    private String answer;

    /** 意图分支 plan膳食搭配/order订单分析/agri农业科普/chat闲聊 */
    private String branch;

    private Date createTime;
}
