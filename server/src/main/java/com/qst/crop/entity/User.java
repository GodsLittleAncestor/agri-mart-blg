package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户（买家 / 农户 / 专家 / 管理员）
 */
@Data
public class User {

    private String userName;
    private String password;
    private String nickName;
    private String phone;
    private String identityNum;
    private String address;
    /** user / expert / admin */
    private String role;
    private Integer integral;
    private Integer credit;
    /** 农户资质等级 A/B/C/D */
    private String farmerLevel;
    private String avatar;
    private String realName;
    /** 0正常 1封禁 */
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
