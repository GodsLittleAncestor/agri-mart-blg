package com.qst.crop.security;

import com.qst.crop.common.BusinessException;
import com.qst.crop.common.StatusCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * 登录与角色拦截器
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtil jwtUtil;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod method)) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (token == null || token.isBlank()) {
            token = request.getHeader("token");
        }
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (token != null && !token.isBlank()) {
            try {
                UserContext.set(jwtUtil.parse(token));
            } catch (Exception e) {
                log.debug("token 解析失败: {}", e.getMessage());
            }
        }

        RequireRole require = method.getMethodAnnotation(RequireRole.class);
        if (require == null) {
            require = method.getBeanType().getAnnotation(RequireRole.class);
        }
        if (require != null) {
            LoginUser user = UserContext.get();
            if (user == null) {
                throw new BusinessException(StatusCode.UNAUTHORIZED, "请先登录");
            }
            boolean allowed = Arrays.asList(require.value()).contains(user.getRole());
            if (!allowed) {
                throw new BusinessException(StatusCode.FORBIDDEN, "没有操作权限");
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        UserContext.clear();
    }
}
