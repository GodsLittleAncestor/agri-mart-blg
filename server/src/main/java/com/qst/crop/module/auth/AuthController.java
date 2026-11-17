package com.qst.crop.module.auth;

import com.qst.crop.common.Result;
import com.qst.crop.module.auth.dto.LoginDTO;
import com.qst.crop.module.auth.dto.RegisterDTO;
import com.qst.crop.module.auth.vo.LoginVO;
import com.qst.crop.security.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return Result.ok("登录成功", authService.login(dto));
    }

    @PostMapping("/register")
    public Result<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return Result.ok("注册成功，请登录", authService.register(dto));
    }

    @GetMapping("/me")
    public Result<LoginVO> me() {
        return Result.ok(authService.current(UserContext.userName()));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }
}
