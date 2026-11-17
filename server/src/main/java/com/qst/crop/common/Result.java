package com.qst.crop.common;

import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回体
 */
@Data
public class Result<T> implements Serializable {

    private int code;
    private String message;
    private T data;
    private long timestamp = System.currentTimeMillis();

    public Result() {}

    public Result(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public static <T> Result<T> ok() {
        return new Result<>(StatusCode.OK, "操作成功", null);
    }

    public static <T> Result<T> ok(T data) {
        return new Result<>(StatusCode.OK, "操作成功", data);
    }

    public static <T> Result<T> ok(String message, T data) {
        return new Result<>(StatusCode.OK, message, data);
    }

    public static <T> Result<T> fail(String message) {
        return new Result<>(StatusCode.ERROR, message, null);
    }

    public static <T> Result<T> fail(int code, String message) {
        return new Result<>(code, message, null);
    }
}
