import com.yunqizhilian.sdk.*;

import java.io.File;
import java.io.FilenameFilter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

/**
 * 云启智联 AI 文档解析 SDK - 批量处理示例。
 *
 * <p>演示如何批量提交文件解析任务并异步收集结果，包括：</p>
 * <ul>
 *   <li>扫描目录下所有支持格式的文件</li>
 *   <li>并发提交多个解析任务</li>
 *   <li>异步轮询并收集所有任务的结果</li>
 *   <li>汇总输出解析统计</li>
 * </ul>
 *
 * <p>注意：生产环境中请根据服务端并发限制调整线程池大小。</p>
 */
public class BatchProcess {

    /** API 密钥 - 请替换为您的实际密钥 */
    private static final String API_KEY = "as-xxxxxxxxxxxx";

    /** 最大并发任务数 */
    private static final int MAX_CONCURRENT = 5;

    /** 单任务最大等待时间（秒） */
    private static final int TASK_TIMEOUT_SECONDS = 300;

    public static void main(String[] args) {
        // 默认扫描目录
        String inputDir = args.length > 0 ? args[0] : "samples/input";
        String docType = args.length > 1 ? args[1] : "bank_receipt";

        System.out.println("========================================");
        System.out.println("  云启智联 AI 文档解析 - 批量处理");
        System.out.println("========================================");
        System.out.println("输入目录: " + inputDir);
        System.out.println("文档类型: " + docType);
        System.out.println();

        // 1. 扫描目录中的文件
        File dir = new File(inputDir);
        if (!dir.exists() || !dir.isDirectory()) {
            System.err.println("输入目录不存在或不是有效目录: " + inputDir);
            System.err.println("请创建目录并放入待解析的文件（pdf/png/jpeg/jpg/bmp/gif）。");
            return;
        }

        File[] files = dir.listFiles(new SupportedFileFilter());
        if (files == null || files.length == 0) {
            System.out.println("目录中未找到支持格式的文件。");
            return;
        }

        System.out.println("找到 " + files.length + " 个待处理文件:");
        for (File f : files) {
            System.out.println("  - " + f.getName() + " (" + formatFileSize(f.length()) + ")");
        }
        System.out.println();

        // 2. 创建客户端
        YunQiZhiLianConfig config = new YunQiZhiLianConfig.Builder()
                .apiKey(API_KEY)
                .readTimeoutMs(180_000)
                .maxRetries(100)
                .pollIntervalMs(3_000)
                .build();
        YunQiZhiLianClient client = new YunQiZhiLianClient(config);

        // 3. 连通性测试
        if (!client.ping()) {
            System.err.println("无法连接到服务端，请检查网络和 API 密钥。");
            return;
        }
        System.out.println("服务连通正常，开始批量处理...\n");

        // 4. 并发提交任务
        ExecutorService submitPool = Executors.newFixedThreadPool(
                Math.min(MAX_CONCURRENT, files.length));
        Map<String, String> taskFileMap = new LinkedHashMap<>(); // taskId -> fileName
        List<Future<TaskResponse>> submitFutures = new ArrayList<>();

        for (File file : files) {
            submitFutures.add(submitPool.submit(() -> {
                System.out.println("[提交] " + file.getName() + " ...");
                return submitByDocType(client, file, docType);
            }));
        }

        // 收集提交结果
        for (int i = 0; i < submitFutures.size(); i++) {
            File file = files[i];
            try {
                TaskResponse resp = submitFutures.get(i).get(30, TimeUnit.SECONDS);
                String taskId = resp.getTaskId();
                taskFileMap.put(taskId, file.getName());
                System.out.println("[成功] " + file.getName() + " -> 任务 ID: " + taskId);
            } catch (Exception e) {
                System.err.println("[失败] " + file.getName() + " 提交失败: " +
                        extractMessage(e));
            }
        }
        submitPool.shutdown();

        if (taskFileMap.isEmpty()) {
            System.err.println("\n所有任务提交失败，批量处理终止。");
            return;
        }

        System.out.println("\n成功提交 " + taskFileMap.size() + "/" + files.length + " 个任务。");
        System.out.println("正在等待所有任务完成...\n");

        // 5. 并发轮询结果
        ExecutorService pollPool = Executors.newFixedThreadPool(
                Math.min(MAX_CONCURRENT, taskFileMap.size()));
        Map<String, Future<TaskResponse>> pollFutures = new LinkedHashMap<>();

        for (String taskId : taskFileMap.keySet()) {
            pollFutures.put(taskId, pollPool.submit(() ->
                    client.waitForResult(taskId, config.getMaxRetries(), config.getPollIntervalMs())));
        }

        // 6. 收集并输出结果
        int successCount = 0;
        int failCount = 0;
        List<String> failedFiles = new ArrayList<>();

        for (Map.Entry<String, Future<TaskResponse>> entry : pollFutures.entrySet()) {
            String taskId = entry.getKey();
            String fileName = taskFileMap.get(taskId);

            try {
                TaskResponse result = entry.getValue().get(TASK_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                List<ParseResult> pages = result.getParseResults(client.getObjectMapper());
                successCount++;

                int totalFields = 0;
                if (pages != null) {
                    for (ParseResult page : pages) {
                        totalFields += page.getFieldCount();
                    }
                }

                System.out.println("[完成] " + fileName + " - " +
                        (pages != null ? pages.size() : 0) + " 页, " +
                        totalFields + " 个字段");

                // 打印首页摘要
                if (pages != null && !pages.isEmpty()) {
                    ParseResult firstPage = pages.get(0);
                    if (firstPage.getPageData() != null && !firstPage.getPageData().isEmpty()) {
                        PageData firstField = firstPage.getPageData().get(0);
                        System.out.println("       首页首字段: " +
                                firstField.getAllFields().keySet().iterator().next() + " = " +
                                truncate(firstField.getAllFields().values().iterator().next(), 50));
                    }
                }

            } catch (TimeoutException e) {
                failCount++;
                failedFiles.add(fileName);
                System.err.println("[超时] " + fileName + " - 等待结果超时");

            } catch (Exception e) {
                failCount++;
                failedFiles.add(fileName);
                System.err.println("[失败] " + fileName + " - " + extractMessage(e));
            }
        }
        pollPool.shutdown();

        // 7. 输出汇总统计
        System.out.println("\n========================================");
        System.out.println("  批量处理完成");
        System.out.println("========================================");
        System.out.println("总文件数:   " + files.length);
        System.out.println("提交成功:   " + taskFileMap.size());
        System.out.println("解析成功:   " + successCount);
        System.out.println("解析失败:   " + failCount);

        if (!failedFiles.isEmpty()) {
            System.out.println("\n失败文件列表:");
            for (String name : failedFiles) {
                System.out.println("  - " + name);
            }
        }

        System.out.println();
    }

    /**
     * 根据文档类型调用对应的解析接口。
     */
    private static TaskResponse submitByDocType(YunQiZhiLianClient client, File file, String docType) {
        switch (docType.toLowerCase()) {
            case "bank_receipt":
                return client.parseBankReceipt(file);
            case "bank_statement":
                return client.parseBankStatement(file);
            case "invoice":
                return client.parseInvoice(file);
            case "file":
            case "general":
                return client.parseFile(file);
            default:
                throw new IllegalArgumentException("不支持的文档类型: " + docType +
                        "。支持的类型: bank_receipt, bank_statement, invoice, file");
        }
    }

    /**
     * 从异常中提取可读的错误信息。
     */
    private static String extractMessage(Throwable e) {
        if (e instanceof ExecutionException && e.getCause() != null) {
            return e.getCause().getMessage();
        }
        return e.getMessage();
    }

    /**
     * 截断字符串。
     */
    private static String truncate(Object value, int maxLen) {
        if (value == null) return "null";
        String str = value.toString();
        return str.length() <= maxLen ? str : str.substring(0, maxLen) + "...";
    }

    /**
     * 格式化文件大小。
     */
    private static String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024));
    }

    /**
     * 支持格式的文件过滤器。
     */
    private static class SupportedFileFilter implements FilenameFilter {
        private static final String[] EXTENSIONS = {".pdf", ".png", ".jpeg", ".jpg", ".bmp", ".gif"};

        @Override
        public boolean accept(File dir, String name) {
            String lower = name.toLowerCase();
            for (String ext : EXTENSIONS) {
                if (lower.endsWith(ext)) {
                    return true;
                }
            }
            return false;
        }
    }
}
