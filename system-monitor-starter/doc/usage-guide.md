# Monitor SDK 核心场景使用指南与示例

本文档汇总了微服务开发中最常见的 5 大业务场景，以及如何使用本 SDK 优雅地进行全链路埋点追踪。

---

## 1. 🌐 HTTP Web 请求 (零侵入自动追踪)

**场景描述**：前端或外部网关发起 HTTP 请求到达本服务 Controller。
**调用方式**：**什么都不用写！** SDK 内置的 `MonitorLogbackFilter` 会自动拦截请求，生成或继承 `traceId`。

```java
@GetMapping("/api/order")
public String createOrder() {
    log.info("接收到创建订单请求, userId=1001");
    // ... 业务逻辑
    log.info("订单创建成功");
    return "success";
}
```

**响应/日志输出示例**：
```json
{"level":"INFO","message":"接收到创建订单请求, userId=1001","traceId":"a1b2c3d4e5f6...","spanId":null,"scene":"upstream_ingress","thread":"http-nio-80"}
{"level":"INFO","message":"订单创建成功","traceId":"a1b2c3d4e5f6...","spanId":null,"scene":"upstream_ingress","thread":"http-nio-80"}
```

---

## 2. 🔌 调用下游外部服务或耗时计算 (嵌套 Span)

**场景描述**：在处理当前请求的过程中，需要调用外部第三方 API（如支付网关），或者执行一段非常耗时的复杂运算。我们希望独立统计这部分代码的耗时，并在树形视图中展示为子节点。
**调用方式**：使用 JDK 7 的 `try-with-resources` 语法配合 `LogTracer.span()`。

```java
@GetMapping("/api/pay")
public String pay() {
    log.info("准备发起支付");
    
    // 开启一个子级 Span
    try (Span span = LogTracer.span("downstream_egress")) {
        log.info("调用微信支付接口...");
        // 模拟外部调用耗时
        Thread.sleep(150); 
    } // 执行完毕，Span 自动 close，打印耗时并恢复原上下文

    log.info("支付结束");
    return "success";
}
```

**响应/日志输出示例**：
```json
{"level":"INFO","message":"准备发起支付","traceId":"a1b2...","spanId":null,"parentSpanId":null,"scene":"upstream_ingress"}
{"level":"INFO","message":"调用微信支付接口...","traceId":"a1b2...","spanId":"span-888","parentSpanId":null,"scene":"downstream_egress"}
{"level":"INFO","message":"Span closed","duration_ms":151,"traceId":"a1b2...","spanId":"span-888","parentSpanId":null,"scene":"downstream_egress"}
{"level":"INFO","message":"支付结束","traceId":"a1b2...","spanId":null,"parentSpanId":null,"scene":"upstream_ingress"}
```

---

## 3. ⚡ 异步线程池处理 (跨线程透传)

**场景描述**：为了提高接口响应速度，主线程把发短信、保存历史记录等不重要的任务丢进线程池异步执行。如果不做处理，子线程会丢失 `traceId`。
**调用方式**：使用 `LogTracer.wrap()` 包装 Runnable / Callable。

```java
@GetMapping("/api/register")
public String register() {
    log.info("用户注册成功入库");

    // 丢入线程池，使用 wrap 透传当前上下文
    CompletableFuture.runAsync(LogTracer.wrap(() -> {
        // 子线程开始执行
        try (Span span = LogTracer.span("async_sms")) {
            log.info("异步发送欢迎短信...");
        }
    }));

    return "success";
}
```

**响应/日志输出示例**：
```json
{"level":"INFO","message":"用户注册成功入库","traceId":"a1b2...","spanId":null,"thread":"http-nio-80"}
{"level":"INFO","message":"异步发送欢迎短信...","traceId":"a1b2...","spanId":"span-999","parentSpanId":null,"scene":"async_sms","thread":"pool-thread-1"}
```
*(注意：主线程和子线程的 thread 名称不同，但 `traceId` 完美一致！)*

---

## 4. ⏰ 定时调度任务 (手动开辟根轨迹)

**场景描述**：系统内部的 `@Scheduled` 定时任务，因为没有 HTTP Web 请求触发，默认没有任何 Trace 上下文。
**调用方式**：使用 `LogTracer.run()` 初始化一个全新的顶级 Trace 上下文。

```java
@Scheduled(cron = "0 0 2 * * ?")
public void generateDailyReport() {
    // 为这个独立的批处理任务分配一个新的 traceId
    LogTracer.run("scheduled_task", () -> {
        log.info("开始生成每日业务报表");
        // ... 耗时逻辑
        log.info("报表生成完毕并上传 OSS");
    });
}
```

**响应/日志输出示例**：
```json
{"level":"INFO","message":"开始生成每日业务报表","traceId":"new_trace_777","spanId":null,"scene":"scheduled_task"}
{"level":"INFO","message":"报表生成完毕并上传 OSS","traceId":"new_trace_777","spanId":null,"scene":"scheduled_task"}
```

---

## 5. 📨 MQ 消息消费者 (分布式断点续传)

**场景描述**：服务 A 发送 Kafka 消息给服务 B。我们希望服务 B 打印的日志，依然挂在服务 A 发出请求时的同一棵 Trace 树上。
**调用方式**：从消息头中提取出上游的 `traceId`，使用 `LogContext.createRootWithTraceId()` 手动复原现场。

```java
@KafkaListener(topics = "ORDER_CREATE_TOPIC")
public void onMessage(ConsumerRecord<String, String> record) {
    // 1. 从 MQ Header 取出上游传递的 traceId
    String traceId = getTraceIdFromHeader(record);

    // 2. 强行以该 traceId 创建上下文
    LogContext.createRootWithTraceId(traceId, "mq_consume", "ORDER_CREATE_TOPIC", "consume");
    try {
        log.info("监听到订单创建消息，准备派发库存扣减");
        // ... 业务逻辑
    } finally {
        // 3. 必须清理现场，防止线程池复用污染
        LogContext.clear();
    }
}
```

**响应/日志输出示例**：
```json
{"level":"INFO","message":"监听到订单创建消息，准备派发库存扣减","traceId":"服务A传过来的老TraceID","spanId":null,"scene":"mq_consume"}
```

---

> [!TIP]
> **总结原则**：
> 只要在 HTTP 入口，SDK 已全自动接管。
> 只要有嵌套层级，就用 `try (Span s = LogTracer.span())`。
> 只要切线程，就用 `LogTracer.wrap()`。
> 只要是 MQ 或是无 HTTP 的独立任务，就在最外层手动 `createRoot` 或 `LogTracer.run()`。
