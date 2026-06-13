package com.yunqizhilian.sdk;

/**
 * 认证异常。
 *
 * <p>当 API 密钥无效、过期或缺失时抛出此异常（HTTP 401/403）。</p>
 *
 * @author 云启智联 SDK
 * @version 1.0.0
 */
public class AuthenticationException extends YunQiZhiLianException {

    private static final long serialVersionUID = 1L;

    /**
     * 构造认证异常。
     *
     * @param message 异常描述（中文）
     */
    public AuthenticationException(String message) {
        super(message);
    }

    /**
     * 构造带有原始原因的认证异常。
     *
     * @param message 异常描述（中文）
     * @param cause   原始异常
     */
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
