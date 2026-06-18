package com.track.adapter.web.response;
/**
 * Result 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

public class Result<T> {
    private Integer code;
    private String message;
    private T data;
    /**
     * Result 方法。
     *
     */

    public Result() {
    }
    /**
     * Result 方法。
     *
     * @param code 参数。
     * @param message 参数。
     * @param data 参数。
     */

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }
    /**
     * success 方法。
     *
     * @param data 参数。
     * @return 返回结果。
     */

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("success");
        result.setData(data);
        return result;
    }
    /**
     * success 方法。
     *
     * @return 返回结果。
     */

    public static <T> Result<T> success() {
        return success(null);
    }
    /**
     * error 方法。
     *
     * @param code 参数。
     * @param message 参数。
     * @return 返回结果。
     */

    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
    /**
     * error 方法。
     *
     * @param message 参数。
     * @return 返回结果。
     */

    public static <T> Result<T> error(String message) {
        return error(500, message);
    }
    /**
     * getCode 方法。
     *
     * @return 返回结果。
     */

    public Integer getCode() {
        return code;
    }
    /**
     * setCode 方法。
     *
     * @param code 参数。
     * @return 返回结果。
     */

    public void setCode(Integer code) {
        this.code = code;
    }
    /**
     * getMessage 方法。
     *
     * @return 返回结果。
     */

    public String getMessage() {
        return message;
    }
    /**
     * setMessage 方法。
     *
     * @param message 参数。
     * @return 返回结果。
     */

    public void setMessage(String message) {
        this.message = message;
    }
    /**
     * getData 方法。
     *
     * @return 返回结果。
     */

    public T getData() {
        return data;
    }
    /**
     * setData 方法。
     *
     * @param data 参数。
     * @return 返回结果。
     */

    public void setData(T data) {
        this.data = data;
    }
}

