package com.dolbyhub.test.controller;

import com.dolbyhub.monitor.context.LogContext;
import com.dolbyhub.monitor.context.LogTracer;
import com.dolbyhub.monitor.context.Span;
import com.dolbyhub.monitor.enums.LoggingSceneEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * TestController
 *
 * @author dashan
 */
@RestController
public class TestController {

    private static final Logger log = LoggerFactory.getLogger(TestController.class);

    // 1. UPSTREAM_INGRESS: Web请求入口（由 LogFilter 自动开启根 Context，无需手动包裹）
    @GetMapping("/test/upstream")
    public String upstream() {
        log.info("收到创建订单请求, userId=10001");
        log.info("写入订单数据");
        return "upstream_ingress log success";
    }

    // 2. DOWNSTREAM_EGRESS: 调用下游外部服务 (使用 try-with-resources 自动切换和恢复)
    @GetMapping("/test/downstream")
    public String downstream() {
        log.info("开始校验参数");
        // 调用下游服务，用 try-with-resources 包裹
        try (Span span = LogTracer.span(LoggingSceneEnum.DOWNSTREAM_EGRESS.getValue())) {
            log.info("调用支付网关预扣款");
        } // 自动恢复到 upstream_ingress
        log.info("写入订单数据 (Scene 已自动恢复)");
        return "downstream_egress log success";
    }

    // 3. INTERNAL: 内部核心逻辑处理 (使用 Span 进行嵌套隔离)
    @GetMapping("/test/internal")
    public String internal() {
        log.info("接收到请求，准备执行内部复杂运算");
        try (Span span = LogTracer.span(LoggingSceneEnum.INTERNAL.getValue())) {
            log.info("执行内部核心业务运算逻辑，如账单计算等");
        }
        log.info("内部运算执行完毕");
        return "internal log success";
    }

    // 4. SCHEDULED: 定时任务执行 (使用 LogTracer.run 包裹)
    @GetMapping("/test/scheduled")
    public String scheduled() {
        // 模拟定时任务：由于是通过 HTTP 触发，我们先清理掉 Filter 自动注入的上下文，完全模拟纯后台任务
        LogContext.clear();

        LogTracer.run(LoggingSceneEnum.SCHEDULED.getValue(), () -> {
            log.info("开始生成日报"); // traceId=新生成, scene=scheduled

            // 还可以嵌套子 Span
            try (Span span = LogTracer.span(LoggingSceneEnum.DOWNSTREAM_EGRESS.getValue())) {
                log.info("上传报表到 OSS"); // scene=downstream_egress
            }

            log.info("日报生成完成"); // scene 恢复为 scheduled
        });
        return "scheduled log success";
    }

    // 5. MQ_CONSUME: 消费消息队列 (手动埋点模拟)
    @GetMapping("/test/mq-consume")
    public String mqConsume() {
        // 模拟从消息头中提取到的 traceId
        String traceId = UUID.randomUUID().toString().replace("-", "");

        // 模拟 MQ 监听器手动创建根上下文
        LogContext.createRootWithTraceId(traceId, LoggingSceneEnum.MQ_CONSUME.getValue(), "order-topic/tagA",
                "consume");
        try {
            log.info("收到订单消息, orderId=ORDER_123");
            log.info("订单消息处理完成");
        } finally {
            LogContext.clear(); // 切记清理
        }
        return "mq_consume log success";
    }

    // 6. MQ_PRODUCE: 发送消息队列 (类似于调用下游，使用 Span 临时切换)
    @GetMapping("/test/mq-produce")
    public String mqProduce() {
        log.info("业务处理完成，准备发送消息");
        try (Span span = LogTracer.span(LoggingSceneEnum.MQ_PRODUCE.getValue())) {
            log.info("向外发送 Kafka/RocketMQ 消息");
        }
        log.info("消息发送成功");
        return "mq_produce log success";
    }

    // 7. ASYNC_TASK: 异步线程池任务 (使用 LogTracer.wrap 传递上下文并嵌套 Span)
    @GetMapping("/test/async-task")
    public String asyncTask() {
        log.info("主线程开始提交异步任务");

        // 包装后提交，上下文自动传递到子线程 (traceId 自动继承)
        CompletableFuture.runAsync(LogTracer.wrap(() -> {
            // 场景A：显式开启一个独立的 Span，此时会产生全新的 spanId，但 parentSpanId 为 null（因为主线程没开启Span）
            try (Span span = LogTracer.span("async_processing")) {
                log.info("进入异步处理流程 (此时自动生成 spanId)");
                
                // 场景B：在现有的 Span 内部再嵌套一个子 Span，此时既有新的 spanId，也会记录上层的 parentSpanId
                try (Span childSpan = LogTracer.span("async_database_save")) {
                    log.info("执行异步落库操作 (此时生成新 spanId，且 parentSpanId 指向 async_processing)");
                }
                
                log.info("落库完成，准备返回 (此时恢复为 async_processing 的 spanId)");
            }
        }));

        log.info("主线程提交异步任务完成");
        return "async_task log success";
    }

    // ================== 模拟远程日志接收服务器 ==================
    @PostMapping("/test/collect-logs")
    public String collectLogs(@RequestBody List<Map<String, Object>> logs) {
        System.out.println("\n\n====== [模拟服务端] 收到远端日志上报 ======");
        System.out.println("本次批量上报数量: " + logs.size() + " 条");
        for (int i = 0; i < logs.size(); i++) {
            Map<String, Object> logItem = logs.get(i);
            System.out.println("日志 " + (i + 1) + ": " + logItem);
        }
        System.out.println("==========================================\n\n");
        return "success";
    }
}