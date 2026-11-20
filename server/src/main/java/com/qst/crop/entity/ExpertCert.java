package com.qst.crop.entity;

import lombok.Data;

/** 专家认证申请（tb_expert_cert） */
@Data
public class ExpertCert {
    private Integer id;
    private String userName;
    private String realName;
    private String title;
    private String fields;
    private String org;
    private String intro;
    private String certImgs;     // JSON 数组字符串
    private Integer status;      // 1审核中 2已通过 3已驳回
    private String auditRemark;
    private String createTime;
    private String updateTime;
}
