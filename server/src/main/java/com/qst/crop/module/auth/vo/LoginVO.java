package com.qst.crop.module.auth.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private String userName;
    private String nickName;
    private String realName;
    private String role;
    private String farmerLevel;
    private String avatar;
    /** 农户认证通过后才能发布商品、档期、作品 */
    private boolean farmer;
    /** 专家认证通过后才能回答问题 */
    private boolean expert;
}
