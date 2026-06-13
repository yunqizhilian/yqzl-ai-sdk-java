# 云启智联 AI 文档解析 Java SDK

> 云启智联 AI 智能文档解析服务官方 Java SDK，支持银行回单、银行对账单、发票及通用文件的智能识别与结构化解析。

## 特性

- 基于 Java 11+ 原生 `HttpClient`，无重型框架依赖
- 完整支持所有解析接口：银行回单、银行对账单、发票、通用文件
- 同时支持本地文件上传和远程 URL 提交
- 内置异步任务轮询机制，自动等待结果返回
- 强类型响应模型，解析结果直接映射为 Java 对象
- 完善的异常体系，错误码清晰可辨
- 线程安全，支持多线程共享使用
- 包含批量处理示例代码

## 环境要求

- **Java 11** 或更高版本
- **Maven 3.6+**（构建工具）

## 安装

### Maven

在 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>com.yunqizhilian</groupId>
    <artifactId>yqzl-ai-sdk</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

在 `build.gradle` 中添加依赖：

```groovy
implementation 'com.yunqizhilian:yqzl-ai-sdk:1.0.0'
```

### 从源码构建

```bash
git clone <repository-url>
cd sdk-java
mvn clean install
```

## 快速开始

### 1. 创建客户端

```java
// 最简方式
YunQiZhiLianClient client = new YunQiZhiLianClient("as-xxxxxxxxxxxx");

// 自定义配置
YunQiZhiLianConfig config = new YunQiZhiLianConfig.Builder()
        .apiKey("as-xxxxxxxxxxxx")
        .baseUrl("http://8.135.62.13:5000")
        .connectTimeoutMs(15_000)    // 连接超时 15 秒
        .readTimeoutMs(180_000)      // 读取超时 3 分钟
        .pollIntervalMs(5_000)       // 轮询间隔 5 秒
        .maxRetries(60)              // 最大重试次数
        .build();
YunQiZhiLianClient client = new YunQiZhiLianClient(config);
```

### 2. 解析银行回单

```java
// 提交本地文件
TaskResponse response = client.parseBankReceipt(new File("receipt.pdf"));
String taskId = response.getTaskId();
System.out.println("任务 ID: " + taskId);

// 等待解析完成
TaskResponse result = client.waitForResult(taskId);
List<ParseResult> pages = result.getParseResults(client.getObjectMapper());

// 遍历结果
for (ParseResult page : pages) {
    System.out.println("第 " + page.getPageIndex() + " 页:");
    for (PageData field : page.getPageData()) {
        field.getAllFields().forEach((k, v) ->
            System.out.println("  " + k + ": " + v));
    }
}
```

### 3. 通过 URL 解析发票

```java
TaskResponse response = client.parseInvoiceFromUrl(
        "https://example.com/invoice.jpg", null);
TaskResponse result = client.waitForResult(response.getTaskId());
```

### 4. 手动轮询结果

```java
for (int i = 0; i < 30; i++) {
    try {
        TaskResponse result = client.getResult(taskId);
        // 处理结果
        break;
    } catch (TaskPendingException e) {
        System.out.println("任务处理中，等待重试...");
        Thread.sleep(3000);
    }
}
```

### 5. 连通性测试

```java
if (client.ping()) {
    System.out.println("服务连通正常");
} else {
    System.out.println("无法连接服务端");
}
```

## API 参考

### 接口列表

| 方法 | 说明 | 参数 |
|------|------|------|
| `parseBankReceipt(File file)` | 解析银行回单（本地文件） | 本地文件 |
| `parseBankReceipt(File file, String callbackUrl)` | 解析银行回单（含回调） | 本地文件 + 回调地址 |
| `parseBankReceiptFromUrl(String url, String callbackUrl)` | 解析银行回单（URL） | 文件 URL + 回调地址 |
| `parseBankStatement(File file)` | 解析银行对账单（本地文件） | 本地文件 |
| `parseBankStatementFromUrl(String url, String callbackUrl)` | 解析银行对账单（URL） | 文件 URL + 回调地址 |
| `parseInvoice(File file)` | 发票识别（本地文件） | 本地文件 |
| `parseInvoiceFromUrl(String url, String callbackUrl)` | 发票识别（URL） | 文件 URL + 回调地址 |
| `parseFile(File file)` | 通用文件解析（本地文件） | 本地文件 |
| `parseFileFromUrl(String url, String callbackUrl)` | 通用文件解析（URL） | 文件 URL + 回调地址 |
| `getResult(String taskId)` | 单次查询任务结果 | 任务 ID |
| `waitForResult(String taskId)` | 等待任务完成（默认参数） | 任务 ID |
| `waitForResult(String taskId, int maxRetries, long intervalMs)` | 等待任务完成（自定义参数） | 任务 ID + 重试配置 |
| `ping()` | 测试服务连通性 | 无 |

### 支持的文件格式

| 格式 | MIME 类型 |
|------|-----------|
| PDF | `application/pdf` |
| PNG | `image/png` |
| JPEG/JPG | `image/jpeg` |
| BMP | `image/bmp` |
| GIF | `image/gif` |

## 异常处理

SDK 提供完善的异常层次结构：

```
YunQiZhiLianException          # 基础异常（所有异常的父类）
├── AuthenticationException    # 认证失败（API 密钥无效或过期）
├── TaskPendingException       # 任务尚未完成（code=3007）
└── ApiException               # API 业务错误（携带错误码）
```

### 异常处理示例

```java
try {
    TaskResponse result = client.waitForResult(taskId);
    // 处理结果...

} catch (AuthenticationException e) {
    System.err.println("认证失败，请检查 API 密钥: " + e.getMessage());

} catch (ApiException e) {
    System.err.println("API 错误 [code=" + e.getCode() + "]: " + e.getServerMessage());

} catch (TaskPendingException e) {
    System.err.println("任务未完成 [taskId=" + e.getTaskId() + "]");

} catch (YunQiZhiLianException e) {
    System.err.println("SDK 异常: " + e.getMessage());
}
```

## 错误码说明

| 错误码 | 说明 | 处理方式 |
|--------|------|----------|
| `1000` | 成功 | 正常处理响应数据 |
| `3007` | 任务尚未完成 | 等待后重新查询（SDK 自动处理） |
| 其他 | 业务错误 | 参考 `ApiException.getServerMessage()` |

## 配置参数

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `apiKey` | String | - (必填) | API 授权密钥，以 `as-` 开头 |
| `baseUrl` | String | `http://8.135.62.13:5000` | 服务基础地址 |
| `connectTimeoutMs` | int | `10000` | 连接超时（毫秒） |
| `readTimeoutMs` | int | `120000` | 读取超时（毫秒） |
| `pollIntervalMs` | long | `3000` | 结果轮询间隔（毫秒） |
| `maxRetries` | int | `60` | 最大轮询重试次数 |

## 示例代码

`examples/` 目录下包含完整的示例程序：

- **[QuickStart.java](examples/QuickStart.java)** - 快速开始，涵盖所有基本用法
- **[BatchProcess.java](examples/BatchProcess.java)** - 批量文件处理，支持并发提交和结果收集

运行示例：

```bash
# 编译
mvn compile

# 运行快速开始示例
javac -cp target/classes:$(mvn dependency:build-classpath -q -DincludeScope=compile -Dmdep.outputFile=/dev/stdout) examples/QuickStart.java
java -cp target/classes:examples:$(mvn dependency:build-classpath -q -DincludeScope=compile -Dmdep.outputFile=/dev/stdout) QuickStart
```

## 项目结构

```
sdk-java/
├── pom.xml                                    # Maven 配置
├── README.md                                  # 本文档
├── src/main/java/com/yunqizhilian/sdk/
│   ├── YunQiZhiLianClient.java                # 主客户端
│   ├── YunQiZhiLianConfig.java                # 配置类
│   ├── TaskResponse.java                      # 任务响应模型
│   ├── ParseResult.java                       # 解析结果模型
│   ├── PageData.java                          # 页面字段数据
│   ├── YunQiZhiLianException.java             # 基础异常
│   ├── AuthenticationException.java           # 认证异常
│   ├── TaskPendingException.java              # 任务未完成异常
│   └── ApiException.java                      # API 业务异常
└── examples/
    ├── QuickStart.java                        # 快速开始示例
    └── BatchProcess.java                      # 批量处理示例
```

## 许可证

[Apache License, Version 2.0](https://www.apache.org/licenses/LICENSE-2.0)

## 相关链接

- 云启智联 AI 文档解析服务文档
- [问题反馈](https://github.com/yunqizhilian/yqzl-ai-sdk/issues)
