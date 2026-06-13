import com.yunqizhilian.sdk.*;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * 云启智联 AI 文档解析 SDK - 快速开始示例。
 *
 * <p>演示 SDK 的基本用法，包括：</p>
 * <ul>
 *   <li>创建客户端</li>
 *   <li>提交银行回单解析任务</li>
 *   <li>等待并获取解析结果</li>
 *   <li>使用远程 URL 提交任务</li>
 *   <li>异常处理</li>
 * </ul>
 *
 * <p>运行前请确保：</p>
 * <ol>
 *   <li>已配置有效的 API 密钥</li>
 *   <li>服务端地址可访问</li>
 *   <li>示例文件存在且格式正确</li>
 * </ol>
 */
public class QuickStart {

    /** API 密钥 - 请替换为您的实际密钥 */
    private static final String API_KEY = "as-xxxxxxxxxxxx";

    public static void main(String[] args) {
        // =====================================================================
        // 1. 创建客户端（最简方式）
        // =====================================================================
        YunQiZhiLianClient client = new YunQiZhiLianClient(API_KEY);

        // =====================================================================
        // 2. 连通性测试
        // =====================================================================
        System.out.println("正在测试服务连通性...");
        if (client.ping()) {
            System.out.println("服务连通正常！\n");
        } else {
            System.err.println("无法连接到服务端，请检查网络和 API 密钥。");
            return;
        }

        // =====================================================================
        // 3. 示例一：解析本地银行回单文件
        // =====================================================================
        try {
            System.out.println("=== 示例一：解析本地银行回单 ===");

            File receiptFile = new File("samples/bank_receipt.pdf");
            if (!receiptFile.exists()) {
                System.out.println("示例文件不存在，跳过本地文件解析演示。");
                System.out.println("请将银行回单文件放置到 samples/bank_receipt.pdf 后重试。\n");
            } else {
                // 提交解析任务
                TaskResponse submitResp = client.parseBankReceipt(receiptFile);
                System.out.println("任务提交成功！任务 ID: " + submitResp.getTaskId());

                // 等待解析完成（最多等待 60 次 x 3 秒 = 3 分钟）
                TaskResponse resultResp = client.waitForResult(
                        submitResp.getTaskId(), 60, 3000);

                // 解析并打印结果
                List<ParseResult> pages = resultResp.getParseResults(client.getObjectMapper());
                printParseResults("银行回单", pages);
            }
        } catch (YunQiZhiLianException e) {
            System.err.println("解析银行回单失败: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("未知错误: " + e.getMessage());
        }

        // =====================================================================
        // 4. 示例二：通过 URL 解析发票
        // =====================================================================
        try {
            System.out.println("\n=== 示例二：通过 URL 解析发票 ===");

            String invoiceUrl = "https://example.com/samples/invoice.jpg";

            // 提交 URL 解析任务
            TaskResponse submitResp = client.parseInvoiceFromUrl(invoiceUrl, null);
            System.out.println("发票解析任务已提交！任务 ID: " + submitResp.getTaskId());

            // 等待结果
            TaskResponse resultResp = client.waitForResult(submitResp.getTaskId());
            List<ParseResult> pages = resultResp.getParseResults(client.getObjectMapper());
            printParseResults("发票", pages);

        } catch (YunQiZhiLianException e) {
            System.err.println("解析发票失败: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("未知错误: " + e.getMessage());
        }

        // =====================================================================
        // 5. 示例三：解析银行对账单（手动轮询）
        // =====================================================================
        try {
            System.out.println("\n=== 示例三：手动轮询获取结果 ===");

            String statementUrl = "https://example.com/samples/statement.pdf";
            TaskResponse submitResp = client.parseBankStatementFromUrl(statementUrl, null);
            String taskId = submitResp.getTaskId();
            System.out.println("对账单解析任务已提交！任务 ID: " + taskId);

            // 手动轮询（与 waitForResult 等效）
            int maxAttempts = 30;
            for (int i = 1; i <= maxAttempts; i++) {
                try {
                    TaskResponse resultResp = client.getResult(taskId);
                    List<ParseResult> pages = resultResp.getParseResults(client.getObjectMapper());
                    System.out.println("第 " + i + " 次查询 - 解析完成！");
                    printParseResults("银行对账单", pages);
                    break;
                } catch (TaskPendingException e) {
                    System.out.println("第 " + i + " 次查询 - 任务处理中，3 秒后重试...");
                    Thread.sleep(3000);
                }
            }

        } catch (YunQiZhiLianException e) {
            System.err.println("解析对账单失败: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("未知错误: " + e.getMessage());
        }

        // =====================================================================
        // 6. 示例四：自定义配置
        // =====================================================================
        System.out.println("\n=== 示例四：使用自定义配置 ===");

        YunQiZhiLianConfig customConfig = new YunQiZhiLianConfig.Builder()
                .apiKey(API_KEY)
                .baseUrl("http://8.135.62.13:5000")
                .connectTimeoutMs(15_000)   // 连接超时 15 秒
                .readTimeoutMs(180_000)     // 读取超时 3 分钟
                .pollIntervalMs(5_000)      // 轮询间隔 5 秒
                .maxRetries(36)             // 最多重试 36 次（共 3 分钟）
                .build();

        YunQiZhiLianClient customClient = new YunQiZhiLianClient(customConfig);
        System.out.println("自定义客户端已创建: " + customConfig);

        // =====================================================================
        // 7. 异常处理演示
        // =====================================================================
        System.out.println("\n=== 异常处理参考 ===");

        try {
            // 故意使用无效密钥
            YunQiZhiLianClient badClient = new YunQiZhiLianClient("as-invalid-key");
            badClient.ping();

        } catch (AuthenticationException e) {
            System.out.println("认证异常: " + e.getMessage());

        } catch (ApiException e) {
            System.out.println("API 业务异常 [code=" + e.getCode() + "]: " + e.getServerMessage());

        } catch (TaskPendingException e) {
            System.out.println("任务未完成 [taskId=" + e.getTaskId() + "]: " + e.getMessage());

        } catch (YunQiZhiLianException e) {
            System.out.println("SDK 通用异常: " + e.getMessage());
        }

        System.out.println("\n快速开始示例运行完毕。");
    }

    /**
     * 打印解析结果。
     */
    private static void printParseResults(String docType, List<ParseResult> pages) {
        if (pages == null || pages.isEmpty()) {
            System.out.println(docType + "解析结果为空。");
            return;
        }

        System.out.println(docType + "共解析 " + pages.size() + " 页:");

        for (ParseResult page : pages) {
            System.out.println("  --- 第 " + page.getPageIndex() + " 页 (" +
                    page.getFieldCount() + " 个字段) ---");

            if (page.getPageData() != null) {
                for (PageData field : page.getPageData()) {
                    for (Map.Entry<String, Object> entry : field.getAllFields().entrySet()) {
                        System.out.println("    " + entry.getKey() + ": " + entry.getValue());
                    }
                }
            }
        }
    }
}
