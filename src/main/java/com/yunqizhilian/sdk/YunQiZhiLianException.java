package com.yunqizhilian.sdk;

/**
 * 云启智联 SDK 基础异常类。
 *
 * <p>所有 SDK 内部异常均继承自此类，便于统一捕获和处理。</p>
 *
 * @author 云启智联 SDK
 * @version 1.0.0
 */
public class YunQiZhiLianException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造带有描述信息的异常。
     *
     * @param message 异常描述（中文）
     */
    public YunQiZhiLianException(String message) {
        super(message);
    }

    /**
     * 构造带有描述信息和原始原因的异常。
     *
     * @param message 异常描述（中文）
     * @param cause   原始异常
     */
    public YunQiZhiLianException(String message, Throwable cause) {
        super(message, cause);
    }
}
