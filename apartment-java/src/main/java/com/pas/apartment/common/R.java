package com.pas.apartment.common;

import com.pas.apartment.constant.BusinessCode;
import java.io.Serializable;

/**
 * 统一响应结果类
 * 遵循RESTful API设计规范，所有接口返回统一格式
 * 
 * 响应格式:
 * {
 *   "code": 200,        // 状态码 200成功 400参数错误 401未授权 403禁止访问 404不存在 500系统错误
 *   "message": "success", // 提示信息
 *   "data": {...},       // 数据内容
 *   "timestamp": 1672531200000  // 时间戳
 * }
 *
 */
import lombok.Data;

@Data
/**
 * Java 的 ObjectOutputStream / ObjectInputStream，
 * 就必须实现 Serializable。
 * Jackson、Fastjson、Gson 这些 JSON 库不需要 Serializable
 *
 * 把 R 类实现 Serializable 接口，确保在序列化时不会丢失任何信息
 * java对象->json字符串
 * 用默认 RedisTemplate 或 ObjectOutputStream 的任何变体 → 需要 实现Serializable 接口
 */
public class R<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 状态码 */
    private int code;
    /** 提示信息 */
    private String message;
    /** 数据内容 */
    private T data;
    /** 时间戳 */
    private long timestamp;

    /**
     * 默认构造函数,自动设置时间戳
     */
    public R() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 全参数构造函数
     * @param code 状态码
     * @param message 提示信息
     * @param data 数据内容
     */
    public R(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 成功响应(无数据)
     * @param <T> 泛型类型
     * @return R对象
     */
    public static <T> R<T> ok() {
        return new R<>(BusinessCode.SUCCESS, "success", null);
    }

    /**
     * 成功响应(带数据)
     * @param <T> 泛型类型
     * @param data 数据
     * @return R对象
     */
    public static <T> R<T> ok(T data) {
        return new R<>(BusinessCode.SUCCESS, "success", data);
    }

    /**
     * 成功响应(自定义消息)
     * @param <T> 泛型类型
     * @param message 消息
     * @param data 数据
     * @return R对象
     */
    public static <T> R<T> ok(String message, T data) {
        return new R<>(BusinessCode.SUCCESS, message, data);
    }

    /**
     * 失败响应
     * @param <T> 泛型类型
     * @param code 错误码
     * @param message 错误信息
     * @return R对象
     */
    public static <T> R<T> fail(int code, String message) {
        return new R<>(code, message, null);
    }

    /**
     * 系统错误响应
     * @param <T> 泛型类型
     * @param message 错误信息
     * @return R对象
     */
    public static <T> R<T> fail(String message) {
        return new R<>(BusinessCode.SYSTEM_ERROR, message, null);
    }

}