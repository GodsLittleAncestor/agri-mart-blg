package com.qst.crop.module.auth;

import com.qst.crop.common.BusinessException;
import com.qst.crop.common.StatusCode;
import com.qst.crop.entity.User;
import com.qst.crop.mapper.FarmerProfileMapper;
import com.qst.crop.mapper.UserMapper;
import com.qst.crop.module.auth.dto.LoginDTO;
import com.qst.crop.module.auth.dto.RegisterDTO;
import com.qst.crop.module.auth.vo.LoginVO;
import com.qst.crop.security.JwtUtil;
import com.qst.crop.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserMapper userMapper;
    private final FarmerProfileMapper farmerProfileMapper;
    private final JwtUtil jwtUtil;

    public static String md5(String raw) {
        return DigestUtils.md5DigestAsHex(raw.getBytes(StandardCharsets.UTF_8));
    }

    public LoginVO login(LoginDTO dto) {
        User user = userMapper.selectByUserName(dto.getUserName());
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        if (!user.getPassword().equalsIgnoreCase(md5(dto.getPassword()))) {
            throw new BusinessException("密码不正确");
        }
        if (user.getStatus() != null && user.getStatus() == 1) {
            throw new BusinessException("账号已被封禁，如有疑问请联系平台管理员");
        }
        LoginUser loginUser = new LoginUser(user.getUserName(), user.getRealName(),
                user.getRole(), user.getFarmerLevel(), null);
        return buildVO(user, jwtUtil.generate(loginUser));
    }

    public LoginVO register(RegisterDTO dto) {
        if (userMapper.selectByUserName(dto.getUserName()) != null) {
            throw new BusinessException(StatusCode.CONFLICT, "该账号已被注册");
        }
        User user = new User();
        user.setUserName(dto.getUserName());
        user.setPassword(md5(dto.getPassword()));
        user.setNickName(dto.getNickName());
        user.setPhone(dto.getPhone());
        user.setRole("expert".equals(dto.getRole()) ? "expert" : "user");
        user.setFarmerLevel(null);
        userMapper.insert(user);
        return buildVO(userMapper.selectByUserName(dto.getUserName()), null);
    }

    public LoginVO current(String userName) {
        User user = userMapper.selectByUserName(userName);
        if (user == null) {
            throw new BusinessException(StatusCode.UNAUTHORIZED, "账号不存在");
        }
        return buildVO(user, null);
    }

    private LoginVO buildVO(User user, String token) {
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUserName(user.getUserName());
        vo.setNickName(user.getNickName());
        vo.setRealName(user.getRealName());
        vo.setRole(user.getRole());
        vo.setFarmerLevel(user.getFarmerLevel());
        vo.setAvatar(user.getAvatar());
        vo.setFarmer(farmerProfileMapper != null
                && farmerProfileMapper.selectByFarmerName(user.getUserName()) != null
                && farmerProfileMapper.selectByFarmerName(user.getUserName()).getCertStatus() != null
                && farmerProfileMapper.selectByFarmerName(user.getUserName()).getCertStatus() == 2);
        vo.setExpert("expert".equals(user.getRole()));
        return vo;
    }
}
