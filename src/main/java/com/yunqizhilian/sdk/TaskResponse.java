package com.yunqizhilian.sdk;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 任务提交响应。
 *
 * <p>封装服务端对解析任务提交请求的响应数据。提交成功时包含任务 ID（task_id），
 * 可用于后续查询解析结果。</p>
 *
 * <p>响应 JSON 结构示例：</p>
 * <pre>{@code
 * {
 *   "code": 1000,
 *   "msg": "success",
 *   "data": "...",
 *   "task_id": "550e8400-e29b-41d4-a716-446655440000"
 * }
 * }</pre>
 *
 * @author 云启智联 SDK
 * @version 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TaskResponse {

    /** 成功状态码 */
    public static final int CODE_SUCCESS = 1000;

    /** 任务尚未完成状态码 */
    public static final int CODE_TASK_PENDING = 3007;

    @JsonProperty("code")
    private int code;

    @JsonProperty("msg")
    private String message;

    @JsonProperty("data")
    private Object data;

    @JsonProperty("task_id")
    private String taskId;

    /**
     * 默认构造函数（Jackson 反序列化使用）。
     */
    public TaskResponse() {
    }

    /**
     * 获取响应状态码。
     *
     * <ul>
     *   <li>{@code 1000} - 成功</li>
     *   <li>{@code 3007} - 任务尚未完成</li>
     * </ul>
     *
     * @return 状态码
     */
    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    /**
     * 获取响应描述信息。
     *
     * @return 描述信息（中文）
     */
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * 获取响应数据。
     *
     * <p>提交任务时通常为描述字符串；查询结果时为解析结果列表。</p>
     *
     * @return 响应数据对象
     */
    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    /**
     * 获取任务 ID。
     *
     * <p>提交成功后返回的唯一任务标识，用于查询解析结果。</p>
     *
     * @return 任务 ID（UUID 格式）
     */
    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    /**
     * 判断任务是否提交成功。
     *
     * @return 当 code == 1000 时返回 true
     */
    public boolean isSuccess() {
        return code == CODE_SUCCESS;
    }

    /**
     * 判断任务是否仍在处理中。
     *
     * @return 当 code == 3007 时返回 true
     */
    public boolean isPending() {
        return code == CODE_TASK_PENDING;
    }

    /**
     * 将 data 字段转换为解析结果列表。
     *
     * <p>仅在查询结果接口（{@code /AIService/async_result}）返回且
     * 任务已完成时有效。</p>
     *
     * @param objectMapper Jackson ObjectMapper 实例
     * @return 解析结果列表
     * @throws com.fasterxml.jackson.core.JsonProcessingException JSON 转换失败时抛出
     */
    @SuppressWarnings("unchecked")
    public List<ParseResult> getParseResults(com.fasterxml.jackson.databind.ObjectMapper objectMapper)
            throws com.fasterxml.jackson.core.JsonProcessingException {
        if (data == null) {
            return null;
        }
        String json = objectMapper.writeValueAsString(data);
        return objectMapper.readValue(json,
                objectMapper.getTypeFactory().constructCollectionType(List.class, ParseResult.class));
    }

    @Override
    public String toString() {
        return "TaskResponse{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", taskId='" + taskId + '\'' +
                ", data=" + (data != null ? data.getClass().getSimpleName() : "null") +
                '}';
    }
}
