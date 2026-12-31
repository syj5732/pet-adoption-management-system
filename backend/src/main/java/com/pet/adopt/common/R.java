package com.pet.adopt.common;

import lombok.Data;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Data
public class R<T> implements Serializable {

    private Integer code; // 状态码：200成功，400/500失败

    private String message; // 提示信息

    private T data; // 返回数据

    private Map<String, Object> extra = new HashMap<>(); // 扩展字段

    /**
     * 成功返回结果
     */
    public static <T> R<T> success() {
        return success(null);
    }

    public static <T> R<T> success(T data) {
        R<T> r = new R<>();
        r.code = 200;
        r.message = "操作成功";
        r.data = data;
        return r;
    }

    /**
     * 返回错误信息
     */
    public static <T> R<T> error(String message) {
        R<T> r = new R<>();
        r.code = 400;
        r.message = message;
        return r;
    }

    public static <T> R<T> error(Integer code, String message) {
        R<T> r = new R<>();
        r.code = code;
        r.message = message;
        return r;
    }


    public R<T> putExtra(String key, Object value) {
        this.extra.put(key, value);
        return this;
    }

}
