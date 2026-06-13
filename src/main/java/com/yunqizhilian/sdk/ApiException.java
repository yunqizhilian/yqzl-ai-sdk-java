package com.yunqizhilian.sdk;

/**
 * API 业务异常。
 *
 * <p>当服务端返回非成功的业务错误码时抛出此异常，携带服务端返回的
 * 错误码（code）和错误描述（msg）。</p>
 *
 * <p>常见错误码：</p>
 * <ul>
 *   <li>{@code 1000} - 成功（正常情况不会抛出此异常）</li>
 *   <li>{@code 3007} - 任务尚未完成（通常抛出 {@link TaskPendingException}）</li>
 *   <li>其他 - 业务错误，请查阅服务端文档</li>
 * </ul>
 *
 * @author 云启智联 SDK
 * @version 1.0.0
 */
public class ApiException extends YunQiZhiLianException {

    private static final long serialVersionUID = 1L;

    private final int code;
    private final String serverMessage;

    /**
     * 构造 API 业务异常。
     *
     * @param code          服务端返回的错误码
     * @param serverMessage 服务端返回的错误描述
     */
    public ApiException(int code, String serverMessage) {
        super("API 错误 [code=" + code + "]: " + serverMessage);
        this.code = code;
        this.serverMessage = serverMessage;
    }

    /**
     * 构造带有原始原因的 API 业务异常。
     *
     * @param code          服务端返回的错误码
     * @param serverMessage 服务端返回的错误描述
     * @param cause         原始异常
     */
    public ApiException(int code, String serverMessage, Throwable cause) {
        super("API 错误 [code=" + code + "]: " + serverMessage, cause);
        this.code = code;
        this.serverMessage = serverMessage;
    }

    /**
     * 获取服务端返回的错误码。
     *
     * @return 错误码
     */
    public int getCode() {
        return code;
    }

    /**
     * 获取服务端返回的错误描述。
     *
     * @return 错误描述（中文）
     */
    public String getServerMessage() {
        return serverMessage;
    }
}
