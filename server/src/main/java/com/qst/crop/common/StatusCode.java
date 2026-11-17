package com.qst.crop.common;

/**
 * 统一状态码
 */
public final class StatusCode {

    private StatusCode() {}

    /** 成功 */
    public static final int OK = 200;
    /** 参数错误 */
    public static final int BAD_REQUEST = 400;
    /** 未登录或登录过期 */
    public static final int UNAUTHORIZED = 401;
    /** 无权限 */
    public static final int FORBIDDEN = 403;
    /** 资源不存在 */
    public static final int NOT_FOUND = 404;
    /** 业务冲突（如份额已售罄） */
    public static final int CONFLICT = 409;
    /** 服务器错误 */
    public static final int ERROR = 500;
}
