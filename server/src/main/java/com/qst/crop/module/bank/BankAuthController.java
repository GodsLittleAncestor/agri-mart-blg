package com.qst.crop.module.bank;

import com.qst.crop.common.BusinessException;
import com.qst.crop.common.Result;
import com.qst.crop.entity.BankUser;
import com.qst.crop.mapper.BankUserMapper;
import com.qst.crop.module.auth.AuthService;
import com.qst.crop.security.JwtUtil;
import com.qst.crop.security.LoginUser;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 银行端登录（独立账号体系 tb_bank_user）
 */
@RestController
@RequestMapping("/api/bank/auth")
@RequiredArgsConstructor
public class BankAuthController {

    private final BankUserMapper bankUserMapper;
    private final JwtUtil jwtUtil;

    @Data
    public static class BankLoginDTO {
        @NotBlank(message = "请输入账号")
        private String userName;
        @NotBlank(message = "请输入密码")
        private String password;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody BankLoginDTO dto) {
        BankUser user = bankUserMapper.selectByUserName(dto.getUserName());
        if (user == null) {
            throw new BusinessException("银行账号不存在");
        }
        if (!user.getPassword().equalsIgnoreCase(AuthService.md5(dto.getPassword()))) {
            throw new BusinessException("密码不正确");
        }
        LoginUser loginUser = new LoginUser(user.getUserName(), user.getRealName(),
                "bank", null, user.getBankId());
        String token = jwtUtil.generate(loginUser);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("userName", user.getUserName());
        data.put("realName", user.getRealName());
        data.put("bankId", user.getBankId());
        data.put("role", "bank");
        return Result.ok("登录成功", data);
    }
}
