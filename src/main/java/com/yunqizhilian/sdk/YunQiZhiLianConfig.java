package com.yunqizhilian.sdk;

/**
 * 云启智联 AI 文档解析服务客户端配置。
 *
 * <p>用于配置 SDK 的连接参数，包括 API 密钥、服务地址及超时设置。</p>
 *
 * <p>使用示例：</p>
 * <pre>{@code
 * YunQiZhiLianConfig config = new YunQiZhiLianConfig.Builder()
 *         .apiKey("as-xxxxxxxxxxxx")
 *         .baseUrl("http://8.135.62.13:5000")
 *         .connectTimeoutMs(10_000)
 *         .readTimeoutMs(60_000)
 *         .build();
 * }</pre>
 *
 * @author 云启智联 SDK
 * @version 1.0.0
 */
public class YunQiZhiLianConfig {

    /** 默认服务地址 */
    public static final String DEFAULT_BASE_URL = "http://8.135.62.13:5000";

    /** 默认连接超时（毫秒）：10 秒 */
    public static final int DEFAULT_CONNECT_TIMEOUT_MS = 10_000;

    /** 默认读取超时（毫秒）：120 秒（文件上传及解析耗时较长） */
    public static final int DEFAULT_READ_TIMEOUT_MS = 120_000;

    /** 默认轮询间隔（毫秒）：3 秒 */
    public static final long DEFAULT_POLL_INTERVAL_MS = 3_000;

    /** 默认最大重试次数 */
    public static final int DEFAULT_MAX_RETRIES = 60;

    private final String apiKey;
    private final String baseUrl;
    private final int connectTimeoutMs;
    private final int readTimeoutMs;
    private final long pollIntervalMs;
    private final int maxRetries;

    private YunQiZhiLianConfig(Builder builder) {
        if (builder.apiKey == null || builder.apiKey.trim().isEmpty()) {
            throw new IllegalArgumentException("API 密钥（apiKey）不能为空");
        }
        this.apiKey = builder.apiKey.trim();
        this.baseUrl = builder.baseUrl != null ? builder.baseUrl : DEFAULT_BASE_URL;
        this.connectTimeoutMs = builder.connectTimeoutMs;
        this.readTimeoutMs = builder.readTimeoutMs;
        this.pollIntervalMs = builder.pollIntervalMs;
        this.maxRetries = builder.maxRetries;
    }

    /**
     * 获取 API 密钥。
     *
     * @return API 密钥字符串
     */
    public String getApiKey() {
        return apiKey;
    }

    /**
     * 获取服务基础地址。
     *
     * @return 服务基础地址
     */
    public String getBaseUrl() {
        return baseUrl;
    }

    /**
     * 获取连接超时时间（毫秒）。
     *
     * @return 连接超时毫秒数
     */
    public int getConnectTimeoutMs() {
        return connectTimeoutMs;
    }

    /**
     * 获取读取超时时间（毫秒）。
     *
     * @return 读取超时毫秒数
     */
    public int getReadTimeoutMs() {
        return readTimeoutMs;
    }

    /**
     * 获取结果轮询间隔（毫秒）。
     *
     * @return 轮询间隔毫秒数
     */
    public long getPollIntervalMs() {
        return pollIntervalMs;
    }

    /**
     * 获取最大重试次数。
     *
     * @return 最大重试次数
     */
    public int getMaxRetries() {
        return maxRetries;
    }

    @Override
    public String toString() {
        return "YunQiZhiLianConfig{" +
                "baseUrl='" + baseUrl + '\'' +
                ", connectTimeoutMs=" + connectTimeoutMs +
                ", readTimeoutMs=" + readTimeoutMs +
                ", pollIntervalMs=" + pollIntervalMs +
                ", maxRetries=" + maxRetries +
                '}';
    }

    /**
     * 配置构建器。
     */
    public static class Builder {
        private String apiKey;
        private String baseUrl;
        private int connectTimeoutMs = DEFAULT_CONNECT_TIMEOUT_MS;
        private int readTimeoutMs = DEFAULT_READ_TIMEOUT_MS;
        private long pollIntervalMs = DEFAULT_POLL_INTERVAL_MS;
        private int maxRetries = DEFAULT_MAX_RETRIES;

        /**
         * 设置 API 密钥（必填）。
         *
         * @param apiKey 以 "as-" 开头的授权密钥
         * @return 当前构建器实例
         */
        public Builder apiKey(String apiKey) {
            this.apiKey = apiKey;
            return this;
        }

        /**
         * 设置服务基础地址。
         *
         * @param baseUrl 服务地址，默认 {@value #DEFAULT_BASE_URL}
         * @return 当前构建器实例
         */
        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        /**
         * 设置连接超时时间。
         *
         * @param connectTimeoutMs 连接超时毫秒数，默认 {@value #DEFAULT_CONNECT_TIMEOUT_MS}
         * @return 当前构建器实例
         */
        public Builder connectTimeoutMs(int connectTimeoutMs) {
            if (connectTimeoutMs <= 0) {
                throw new IllegalArgumentException("连接超时必须大于 0");
            }
            this.connectTimeoutMs = connectTimeoutMs;
            return this;
        }

        /**
         * 设置读取超时时间。
         *
         * @param readTimeoutMs 读取超时毫秒数，默认 {@value #DEFAULT_READ_TIMEOUT_MS}
         * @return 当前构建器实例
         */
        public Builder readTimeoutMs(int readTimeoutMs) {
            if (readTimeoutMs <= 0) {
                throw new IllegalArgumentException("读取超时必须大于 0");
            }
            this.readTimeoutMs = readTimeoutMs;
            return this;
        }

        /**
         * 设置异步结果轮询间隔。
         *
         * @param pollIntervalMs 轮询间隔毫秒数，默认 {@value #DEFAULT_POLL_INTERVAL_MS}
         * @return 当前构建器实例
         */
        public Builder pollIntervalMs(long pollIntervalMs) {
            if (pollIntervalMs <= 0) {
                throw new IllegalArgumentException("轮询间隔必须大于 0");
            }
            this.pollIntervalMs = pollIntervalMs;
            return this;
        }

        /**
         * 设置最大重试次数。
         *
         * @param maxRetries 最大重试次数，默认 {@value #DEFAULT_MAX_RETRIES}
         * @return 当前构建器实例
         */
        public Builder maxRetries(int maxRetries) {
            if (maxRetries <= 0) {
                throw new IllegalArgumentException("最大重试次数必须大于 0");
            }
            this.maxRetries = maxRetries;
            return this;
        }

        /**
         * 构建配置对象。
         *
         * @return 不可变的配置对象
         * @throws IllegalArgumentException 若必填参数缺失或无效
         */
        public YunQiZhiLianConfig build() {
            return new YunQiZhiLianConfig(this);
        }
    }
}
