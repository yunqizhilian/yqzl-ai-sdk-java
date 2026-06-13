package com.yunqizhilian.sdk;

/**
 * 任务尚未完成异常。
 *
 * <p>当异步任务仍在处理中（服务端返回 code=3007）时抛出此异常。
 * 调用方可捕获此异常后选择重试或等待。</p>
 *
 * <p>使用示例：</p>
 * <pre>{@code
 * try {
 *     TaskResponse result = client.getResult(taskId);
 * } catch (TaskPendingException e) {
 *     // 任务仍在处理中，稍后重试
 *     System.out.println("任务尚未完成，任务 ID: " + e.getTaskId());
 * }
 * }</pre>
 *
 * @author 云启智联 SDK
 * @version 1.0.0
 */
public class TaskPendingException extends YunQiZhiLianException {

    private static final long serialVersionUID = 1L;

    private final String taskId;

    /**
     * 构造任务未完成异常。
     *
     * @param taskId 任务 ID
     * @param message 异常描述（中文）
     */
    public TaskPendingException(String taskId, String message) {
        super(message);
        this.taskId = taskId;
    }

    /**
     * 获取未完成的任务 ID。
     *
     * @return 任务 ID
     */
    public String getTaskId() {
        return taskId;
    }
}
