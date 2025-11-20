package com.toran.homestay.common;

/**
 * 作者: toran
 * 时间: 2025/11/20 19:27
 * 描述:
 */


import lombok.Data;
import java.io.Serializable;

@Data
public class R<T> implements Serializable {
    private Integer code; // 状态码，20000 表示成功
    private String message; // 提示信息
    private T data; // 返回数据

    public static <T> R<T> success(T data) {
        R<T> r = new R<>();
        r.code = 20000;
        r.message = "操作成功";
        r.data = data;
        return r;
    }

    public static <T> R<T> success(String message, T data) {
        R<T> r = new R<>();
        r.code = 20000;
        r.message = message;
        r.data = data;
        return r;
    }

    public static <T> R<T> error(Integer code, String message) {
        R<T> r = new R<>();
        r.code = code;
        r.message = message;
        return r;
    }
}