package com.qst.crop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 银行账号
 */
@Data
public class BankUser {

    private String userName;

    private Integer bankId;

    private String password;

    private String realName;

    private String phone;

    private String role;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
