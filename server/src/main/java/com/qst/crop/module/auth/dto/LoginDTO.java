package com.qst.crop.module.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDTO {

    @NotBlank(message = "请输入账号")
    private String userName;

    @NotBlank(message = "请输入密码")
    private String password;
}
