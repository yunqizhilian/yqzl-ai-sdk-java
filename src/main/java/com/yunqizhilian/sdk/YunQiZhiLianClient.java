package com.yunqizhilian.sdk;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 云启智联 AI 文档解析服务客户端。
 *
 * <p>提供对云启智联智能文档解析服务的完整 API 访问，包括：</p>
 * <ul>
 *   <li>银行回单解析（{@link #parseBankReceipt}）</li>
 *   <li>银行对账单解析（{@link #parseBankStatement}）</li>
 *   <li>发票识别（{@link #parseInvoice}）</li>
 *   <li>通用文件解析（{@link #parseFile}）</li>
 *   <li>异步结果查询（{@link #getResult} / {@link #waitForResult}）</li>
 * </ul>
 *
 * <h3>快速开始</h3>
 * <pre>{@code
 * // 创建客户端
 * YunQiZhiLianClient client = new YunQiZhiLianClient("as-xxxxxxxxxxxx");
 *
 * // 提交解析任务（本地文件）
 * TaskResponse submit = client.parseBankReceipt(new File("receipt.pdf"));
 * String taskId = submit.getTaskId();
 *
 * // 等待解析完成并获取结果
 * TaskResponse result = client.waitForResult(taskId);
 * List<ParseResult> pages = result.getParseResults(objectMapper);
 * }</pre>
 *
 * <h3>支持的文档格式</h3>
 * <p>PDF、PNG、JPEG（JPG）、BMP、GIF</p>
 *
 * <h3>线程安全</h3>
 * <p>此客户端是线程安全的，可在多线程环境中共享使用。底层
 * {@link HttpClient} 实例在构造时创建并在多次请求间复用。</p>
 *
 * @author 云启智联 SDK
 * @version 1.0.0
 * @see YunQiZhiLianConfig
 * @see TaskResponse
 * @see ParseResult
 */
public class YunQiZhiLianClient {

    // -------------------------------------------------------------------------
    // 常量
    // -------------------------------------------------------------------------

    /** 银行回单解析接口路径 */
    private static final String PATH_BANK_RECEIPT = "/AIService/bank_receipt_parsing";

    /** 银行对账单解析接口路径 */
    private static final String PATH_BANK_STATEMENT = "/AIService/bank_statement_parsing";

    /** 发票识别接口路径 */
    private static final String PATH_INVOICE = "/AIService/invoice_parsing";

    /** 通用文件解析接口路径 */
    private static final String PATH_FILE = "/AIService/file_parsing";

    /** 异步结果查询接口路径 */
    private static final String PATH_ASYNC_RESULT = "/AIService/async_result";

    /** 支持的文件扩展名 */
    private static final Set<String> SUPPORTED_EXTENSIONS = Collections.unmodifiableSet(
            new HashSet<>(Arrays.asList("pdf", "png", "jpeg", "jpg", "bmp", "gif"))
    );

    /** 换行符 */
    private static final String CRLF = "\r\n";

    /** 成功状态码 */
    private static final int CODE_SUCCESS = 1000;

    /** 任务尚未完成状态码 */
    private static final int CODE_TASK_PENDING = 3007;

    // -------------------------------------------------------------------------
    // 实例字段
    // -------------------------------------------------------------------------

    private final YunQiZhiLianConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    // -------------------------------------------------------------------------
    // 构造函数
    // -------------------------------------------------------------------------

    /**
     * 使用 API 密钥创建客户端（采用默认配置）。
     *
     * @param apiKey 以 "as-" 开头的授权密钥
     * @throws IllegalArgumentException 若 apiKey 为空
     */
    public YunQiZhiLianClient(String apiKey) {
        this(new YunQiZhiLianConfig.Builder().apiKey(apiKey).build());
    }

    /**
     * 使用自定义配置创建客户端。
     *
     * @param config 客户端配置对象
     * @throws IllegalArgumentException 若配置无效
     */
    public YunQiZhiLianClient(YunQiZhiLianConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("配置对象不能为空");
        }
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(config.getConnectTimeoutMs()))
                .build();
        this.objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    // -------------------------------------------------------------------------
    // 解析接口 - 本地文件上传
    // -------------------------------------------------------------------------

    /**
     * 解析银行回单（本地文件上传）。
     *
     * @param file 本地文件（支持 pdf/png/jpeg/jpg/bmp/gif）
     * @return 任务提交响应，包含 taskId
     * @throws YunQiZhiLianException 请求失败时抛出
     * @see #parseBankReceipt(File, String)
     */
    public TaskResponse parseBankReceipt(File file) {
        return parseBankReceipt(file, null);
    }

    /**
     * 解析银行回单（本地文件上传，支持回调）。
     *
     * @param file        本地文件
     * @param callbackUrl 异步回调地址（可选，为 null 时忽略）
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     */
    public TaskResponse parseBankReceipt(File file, String callbackUrl) {
        return submitFileTask(PATH_BANK_RECEIPT, file, callbackUrl);
    }

    /**
     * 解析银行回单（远程文件 URL）。
     *
     * @param fileUrl     远程文件地址
     * @param callbackUrl 异步回调地址（可选）
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     */
    public TaskResponse parseBankReceiptFromUrl(String fileUrl, String callbackUrl) {
        return submitUrlTask(PATH_BANK_RECEIPT, fileUrl, callbackUrl);
    }

    /**
     * 解析银行对账单（本地文件上传）。
     *
     * @param file 本地文件
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     * @see #parseBankStatement(File, String)
     */
    public TaskResponse parseBankStatement(File file) {
        return parseBankStatement(file, null);
    }

    /**
     * 解析银行对账单（本地文件上传，支持回调）。
     *
     * @param file        本地文件
     * @param callbackUrl 异步回调地址（可选）
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     */
    public TaskResponse parseBankStatement(File file, String callbackUrl) {
        return submitFileTask(PATH_BANK_STATEMENT, file, callbackUrl);
    }

    /**
     * 解析银行对账单（远程文件 URL）。
     *
     * @param fileUrl     远程文件地址
     * @param callbackUrl 异步回调地址（可选）
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     */
    public TaskResponse parseBankStatementFromUrl(String fileUrl, String callbackUrl) {
        return submitUrlTask(PATH_BANK_STATEMENT, fileUrl, callbackUrl);
    }

    /**
     * 发票识别（本地文件上传）。
     *
     * @param file 本地文件
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     * @see #parseInvoice(File, String)
     */
    public TaskResponse parseInvoice(File file) {
        return parseInvoice(file, null);
    }

    /**
     * 发票识别（本地文件上传，支持回调）。
     *
     * @param file        本地文件
     * @param callbackUrl 异步回调地址（可选）
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     */
    public TaskResponse parseInvoice(File file, String callbackUrl) {
        return submitFileTask(PATH_INVOICE, file, callbackUrl);
    }

    /**
     * 发票识别（远程文件 URL）。
     *
     * @param fileUrl     远程文件地址
     * @param callbackUrl 异步回调地址（可选）
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     */
    public TaskResponse parseInvoiceFromUrl(String fileUrl, String callbackUrl) {
        return submitUrlTask(PATH_INVOICE, fileUrl, callbackUrl);
    }

    /**
     * 通用文件解析（本地文件上传）。
     *
     * @param file 本地文件
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     * @see #parseFile(File, String)
     */
    public TaskResponse parseFile(File file) {
        return parseFile(file, null);
    }

    /**
     * 通用文件解析（本地文件上传，支持回调）。
     *
     * @param file        本地文件
     * @param callbackUrl 异步回调地址（可选）
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     */
    public TaskResponse parseFile(File file, String callbackUrl) {
        return submitFileTask(PATH_FILE, file, callbackUrl);
    }

    /**
     * 通用文件解析（远程文件 URL）。
     *
     * @param fileUrl     远程文件地址
     * @param callbackUrl 异步回调地址（可选）
     * @return 任务提交响应
     * @throws YunQiZhiLianException 请求失败时抛出
     */
    public TaskResponse parseFileFromUrl(String fileUrl, String callbackUrl) {
        return submitUrlTask(PATH_FILE, fileUrl, callbackUrl);
    }

    // -------------------------------------------------------------------------
    // 结果查询
    // -------------------------------------------------------------------------

    /**
     * 单次查询异步任务的解析结果。
     *
     * <p>若任务仍在处理中（code=3007），将抛出 {@link TaskPendingException}。
     * 若需要自动轮询直到完成，请使用 {@link #waitForResult(String)}。</p>
     *
     * @param taskId 任务 ID（提交任务时返回）
     * @return 包含解析结果的响应对象
     * @throws TaskPendingException    任务尚未完成
     * @throws ApiException            服务端返回业务错误
     * @throws AuthenticationException 认证失败
     * @throws YunQiZhiLianException   网络或其他异常
     */
    public TaskResponse getResult(String taskId) {
        if (taskId == null || taskId.trim().isEmpty()) {
            throw new IllegalArgumentException("任务 ID（taskId）不能为空");
        }

        String url = config.getBaseUrl() + PATH_ASYNC_RESULT;
        String jsonBody;
        try {
            jsonBody = objectMapper.writeValueAsString(Collections.singletonMap("task_id", taskId));
        } catch (Exception e) {
            throw new YunQiZhiLianException("构造请求体失败", e);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", config.getApiKey())
                .header("Content-Type", "application/json; charset=utf-8")
                .timeout(Duration.ofMillis(config.getReadTimeoutMs()))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        TaskResponse response = executeRequest(request);

        if (response.isPending()) {
            throw new TaskPendingException(taskId, "任务尚未完成，请稍后重试。任务 ID: " + taskId);
        }

        handleResponseErrors(response);
        return response;
    }

    /**
     * 等待异步任务完成并返回结果（使用默认轮询参数）。
     *
     * <p>使用配置中的轮询间隔和最大重试次数。</p>
     *
     * @param taskId 任务 ID
     * @return 包含解析结果的响应对象
     * @throws YunQiZhiLianException 超时或发生其他异常
     * @see #waitForResult(String, int, long)
     */
    public TaskResponse waitForResult(String taskId) {
        return waitForResult(taskId, config.getMaxRetries(), config.getPollIntervalMs());
    }

    /**
     * 等待异步任务完成并返回结果。
     *
     * <p>以固定间隔轮询任务状态，直到任务完成、失败或超过最大重试次数。</p>
     *
     * @param taskId     任务 ID
     * @param maxRetries 最大重试次数
     * @param intervalMs 轮询间隔（毫秒）
     * @return 包含解析结果的响应对象
     * @throws YunQiZhiLianException 超时或发生其他异常
     */
    public TaskResponse waitForResult(String taskId, int maxRetries, long intervalMs) {
        if (taskId == null || taskId.trim().isEmpty()) {
            throw new IllegalArgumentException("任务 ID（taskId）不能为空");
        }
        if (maxRetries <= 0) {
            throw new IllegalArgumentException("最大重试次数必须大于 0");
        }
        if (intervalMs <= 0) {
            throw new IllegalArgumentException("轮询间隔必须大于 0");
        }

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                return getResult(taskId);
            } catch (TaskPendingException e) {
                if (attempt == maxRetries) {
                    throw new YunQiZhiLianException(
                            "等待任务完成超时（已重试 " + maxRetries + " 次）。任务 ID: " + taskId, e);
                }
                try {
                    Thread.sleep(intervalMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new YunQiZhiLianException("等待任务结果时被中断。任务 ID: " + taskId, ie);
                }
            }
        }

        // 理论上不会到达此处
        throw new YunQiZhiLianException("等待任务完成异常。任务 ID: " + taskId);
    }

    // -------------------------------------------------------------------------
    // 连通性测试
    // -------------------------------------------------------------------------

    /**
     * 测试与服务端的连通性。
     *
     * <p>向服务端发送一个轻量级请求，验证网络连通和认证是否有效。
     * 若连通正常返回 true，否则返回 false。</p>
     *
     * @return 连通正常返回 true，否则返回 false
     */
    public boolean ping() {
        try {
            // 使用一个不存在的 taskId 查询，若服务端响应（即使是业务错误）说明连通正常
            String url = config.getBaseUrl() + PATH_ASYNC_RESULT;
            String jsonBody = objectMapper.writeValueAsString(
                    Collections.singletonMap("task_id", "ping-test-" + UUID.randomUUID()));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", config.getApiKey())
                    .header("Content-Type", "application/json; charset=utf-8")
                    .timeout(Duration.ofMillis(config.getConnectTimeoutMs()))
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> httpResponse = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            int statusCode = httpResponse.statusCode();
            // 认证失败说明网络通但密钥无效
            if (statusCode == 401 || statusCode == 403) {
                return false;
            }
            // 其他状态码（200 等）表示网络连通
            return statusCode >= 200 && statusCode < 500;
        } catch (Exception e) {
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // 获取配置（供高级用法使用）
    // -------------------------------------------------------------------------

    /**
     * 获取当前客户端配置（不可变对象）。
     *
     * @return 客户端配置
     */
    public YunQiZhiLianConfig getConfig() {
        return config;
    }

    /**
     * 获取内部使用的 ObjectMapper（可用于反序列化 ParseResult）。
     *
     * @return Jackson ObjectMapper 实例
     */
    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    // -------------------------------------------------------------------------
    // 内部实现 - 提交任务
    // -------------------------------------------------------------------------

    /**
     * 提交本地文件解析任务。
     */
    private TaskResponse submitFileTask(String path, File file, String callbackUrl) {
        validateFile(file);

        String url = config.getBaseUrl() + path;
        String boundary = "----YunQiZhiLianSDK" + UUID.randomUUID().toString().replace("-", "");

        byte[] multipartBody;
        try {
            multipartBody = buildMultipartBody(file, callbackUrl, boundary);
        } catch (IOException e) {
            throw new YunQiZhiLianException("读取文件内容失败: " + file.getAbsolutePath(), e);
        }

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", config.getApiKey())
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .timeout(Duration.ofMillis(config.getReadTimeoutMs()))
                .POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody))
                .build();

        TaskResponse response = executeRequest(request);
        handleResponseErrors(response);
        return response;
    }

    /**
     * 提交远程 URL 文件解析任务。
     */
    private TaskResponse submitUrlTask(String path, String fileUrl, String callbackUrl) {
        if (fileUrl == null || fileUrl.trim().isEmpty()) {
            throw new IllegalArgumentException("文件 URL（fileUrl）不能为空");
        }

        String url = config.getBaseUrl() + path;

        java.util.Map<String, String> formFields = new java.util.LinkedHashMap<>();
        formFields.put("file_url", fileUrl.trim());
        if (callbackUrl != null && !callbackUrl.trim().isEmpty()) {
            formFields.put("callback_url", callbackUrl.trim());
        }

        String boundary = "----YunQiZhiLianSDK" + UUID.randomUUID().toString().replace("-", "");
        byte[] multipartBody = buildFormMultipartBody(formFields, boundary);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", config.getApiKey())
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .timeout(Duration.ofMillis(config.getReadTimeoutMs()))
                .POST(HttpRequest.BodyPublishers.ofByteArray(multipartBody))
                .build();

        TaskResponse response = executeRequest(request);
        handleResponseErrors(response);
        return response;
    }

    // -------------------------------------------------------------------------
    // 内部实现 - HTTP 执行
    // -------------------------------------------------------------------------

    /**
     * 执行 HTTP 请求并解析响应。
     */
    private TaskResponse executeRequest(HttpRequest request) {
        HttpResponse<String> httpResponse;
        try {
            httpResponse = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new YunQiZhiLianException("网络请求失败: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new YunQiZhiLianException("网络请求被中断", e);
        }

        int statusCode = httpResponse.statusCode();
        String responseBody = httpResponse.body();

        // HTTP 级别认证错误
        if (statusCode == 401 || statusCode == 403) {
            throw new AuthenticationException(
                    "认证失败，请检查 API 密钥是否正确（HTTP " + statusCode + "）。响应: " + responseBody);
        }

        // 解析 JSON 响应
        TaskResponse taskResponse;
        try {
            taskResponse = objectMapper.readValue(responseBody, TaskResponse.class);
        } catch (Exception e) {
            throw new YunQiZhiLianException(
                    "解析服务端响应失败（HTTP " + statusCode + "）。响应内容: " + responseBody, e);
        }

        return taskResponse;
    }

    /**
     * 检查响应中的错误并抛出相应异常。
     */
    private void handleResponseErrors(TaskResponse response) {
        if (response.isSuccess() || response.isPending()) {
            return;
        }
        throw new ApiException(response.getCode(), response.getMessage());
    }

    // -------------------------------------------------------------------------
    // 内部实现 - Multipart 构造
    // -------------------------------------------------------------------------

    /**
     * 构造包含文件上传的 multipart/form-data 请求体。
     */
    private byte[] buildMultipartBody(File file, String callbackUrl, String boundary)
            throws IOException {
        java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();

        // 文件部分
        writeFilePart(outputStream, file, boundary);

        // callback_url 部分（可选）
        if (callbackUrl != null && !callbackUrl.trim().isEmpty()) {
            writeFieldPart(outputStream, "callback_url", callbackUrl.trim(), boundary);
        }

        // 结束边界
        outputStream.write(("--" + boundary + "--" + CRLF).getBytes(StandardCharsets.UTF_8));

        return outputStream.toByteArray();
    }

    /**
     * 构造仅包含表单字段的 multipart/form-data 请求体。
     */
    private byte[] buildFormMultipartBody(java.util.Map<String, String> fields, String boundary) {
        try {
            java.io.ByteArrayOutputStream outputStream = new java.io.ByteArrayOutputStream();

            for (java.util.Map.Entry<String, String> entry : fields.entrySet()) {
                writeFieldPart(outputStream, entry.getKey(), entry.getValue(), boundary);
            }

            // 结束边界
            outputStream.write(("--" + boundary + "--" + CRLF).getBytes(StandardCharsets.UTF_8));

            return outputStream.toByteArray();
        } catch (IOException e) {
            throw new YunQiZhiLianException("构造请求体失败", e);
        }
    }

    /**
     * 写入文件部分到 multipart 输出流。
     */
    private void writeFilePart(java.io.ByteArrayOutputStream outputStream, File file, String boundary)
            throws IOException {
        String mimeType = guessMimeType(file.getName());
        String filename = file.getName();

        StringBuilder header = new StringBuilder();
        header.append("--").append(boundary).append(CRLF);
        header.append("Content-Disposition: form-data; name=\"file\"; filename=\"")
                .append(filename).append("\"").append(CRLF);
        header.append("Content-Type: ").append(mimeType).append(CRLF);
        header.append(CRLF);

        outputStream.write(header.toString().getBytes(StandardCharsets.UTF_8));

        // 写入文件内容
        byte[] fileBytes = Files.readAllBytes(file.toPath());
        outputStream.write(fileBytes);
        outputStream.write(CRLF.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 写入表单字段部分到 multipart 输出流。
     */
    private void writeFieldPart(java.io.ByteArrayOutputStream outputStream,
                                String fieldName, String fieldValue, String boundary)
            throws IOException {
        StringBuilder part = new StringBuilder();
        part.append("--").append(boundary).append(CRLF);
        part.append("Content-Disposition: form-data; name=\"").append(fieldName).append("\"").append(CRLF);
        part.append(CRLF);
        part.append(fieldValue).append(CRLF);

        outputStream.write(part.toString().getBytes(StandardCharsets.UTF_8));
    }

    // -------------------------------------------------------------------------
    // 内部实现 - 工具方法
    // -------------------------------------------------------------------------

    /**
     * 验证本地文件是否合法。
     */
    private void validateFile(File file) {
        if (file == null) {
            throw new IllegalArgumentException("文件对象不能为 null");
        }
        if (!file.exists()) {
            throw new IllegalArgumentException("文件不存在: " + file.getAbsolutePath());
        }
        if (!file.isFile()) {
            throw new IllegalArgumentException("指定路径不是文件: " + file.getAbsolutePath());
        }
        if (!file.canRead()) {
            throw new IllegalArgumentException("文件不可读: " + file.getAbsolutePath());
        }

        String extension = getFileExtension(file.getName());
        if (!SUPPORTED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException(
                    "不支持的文件格式: " + extension + "。支持的格式: " + SUPPORTED_EXTENSIONS);
        }
    }

    /**
     * 获取文件扩展名（不含点号）。
     */
    private String getFileExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        if (lastDot < 0 || lastDot == filename.length() - 1) {
            return "";
        }
        return filename.substring(lastDot + 1);
    }

    /**
     * 根据文件名推断 MIME 类型。
     */
    private String guessMimeType(String filename) {
        String ext = getFileExtension(filename).toLowerCase();
        switch (ext) {
            case "pdf":
                return "application/pdf";
            case "png":
                return "image/png";
            case "jpeg":
            case "jpg":
                return "image/jpeg";
            case "bmp":
                return "image/bmp";
            case "gif":
                return "image/gif";
            default:
                return "application/octet-stream";
        }
    }
}
