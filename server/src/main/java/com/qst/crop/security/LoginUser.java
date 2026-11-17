package com.qst.crop.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 当前登录用户（只放必要信息，不放密码）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser implements Serializable {

    private String userName;
    private String realName;
    private String role;
    private String farmerLevel;
    private Integer bankId;
}
