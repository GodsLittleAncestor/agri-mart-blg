package com.qst.crop.entity;

import lombok.Data;

/** 专家名片（联查 tb_user 后返回给前端） */
@Data
public class ExpertProfile {
    private Integer id;
    private String userName;      // tb_user.user_name
    private String displayName;   // tb_user.real_name / nick_name
    private String avatar;        // tb_user.avatar（文件名）
    private String title;         // 头衔
    private String fields;        // 擅长领域
    private String org;           // 所属机构
    private String intro;         // 简介
    private Integer consultCount; // 累计答复数
    private Integer sort;
}
