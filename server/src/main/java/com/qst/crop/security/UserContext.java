package com.qst.crop.security;

import com.qst.crop.common.BusinessException;
import com.qst.crop.common.StatusCode;

/**
 * 当前请求的登录用户，基于 ThreadLocal
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {}

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BusinessException(StatusCode.UNAUTHORIZED, "请先登录");
        }
        return user;
    }

    public static String userName() {
        return require().getUserName();
    }

    public static String role() {
        LoginUser user = get();
        return user == null ? null : user.getRole();
    }

    public static boolean isAdmin() {
        return "admin".equals(role());
    }

    public static void clear() {
        HOLDER.remove();
    }
}
