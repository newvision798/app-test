# 零侵入全链路追踪日志 SDK 设计方案

## 1. 设计背景与痛点
在微服务架构或复杂单体应用中，一次业务请求往往会跨越多个方法、组件甚至是异步线程池。传统的日志记录方式需要手动在每一处业务代码中传递和打印 `traceId`，导致：
- **业务代码污染严重**：满屏的 `MDC.put` 和显式参数传递，核心业务逻辑被日志代码淹没。
- **跨线程丢失**：遇到 `@Async` 或使用自定义线程池时，主线程的上下文瞬间丢失，链路断裂。
- **第三方日志干扰**：Spring Boot、Tomcat 等系统框架的日志如果一并被强行格式化，不仅排查困难，还会极大地浪费磁盘空间和远程上报的网络带宽。

本系统监控 SDK（`system-monitor-starter`）旨在提供一种**零侵入、自动上下文流转、按需接管输出**的企业级日志链路追踪解决方案。

---

## 2. 核心架构设计

### 2.1 顶级拦截与自动注入 (LogFilter)
采用最高优先级的 `OncePerRequestFilter` 统一接管所有的 HTTP 流量入口。
- **TraceID 透传与生成**：优先从 HTTP Header（如 `X-Trace-Id`）中提取上游网关传递的追踪标识；若无，则自动生成全局唯一的 UUID。
- **上下文绑定**：请求到达时，将 `traceId`、`scene`、`path` 等环境参数一次性注入到 SLF4J 的 `MDC` (Mapped Diagnostic Context) 线程上下文中。
- **自动清理避坑**：通过 `try-finally` 代码块确保在请求结束时必定执行 `LogContext.clear()`，彻底杜绝因 Tomcat 线程池复用导致的内存泄漏或上下文串联错乱。

### 2.2 核心概念：Scene (应用场景标记)
使用 `LoggingSceneEnum` 精确刻画请求的生命周期与执行环境，方便后续在 ELK 日志中心排查时快速过滤定位瓶颈：
- `UPSTREAM_INGRESS`：网关或上游 Web 流量入口
- `DOWNSTREAM_EGRESS`：对外发起第三方/下游 RPC 的 HTTP 调用
- `INTERNAL`：内部核心复杂业务逻辑运算隔离
- `SCHEDULED`：后台定时调度任务
- `MQ_CONSUME` / `MQ_PRODUCE`：消息队列的消费与生产动作
- `ASYNC_TASK`：线程池异步耗时任务处理

### 2.3 上下文动态切换机制：Span (try-with-resources)
在单次 HTTP 请求的主干道中，经常包含多次外部 API 调用（`DOWNSTREAM_EGRESS`）。为了精确切分这段子耗时，且不污染原本的主干上下文，设计了基于 `AutoCloseable` 接口的 `Span` 机制。
```java
log.info("准备调用外部接口"); // 此时处于 upstream_ingress
// 使用 try-with-resources 语法，自动完成上下文切换与销毁恢复
try (Span span = LogTracer.span(LoggingSceneEnum.DOWNSTREAM_EGRESS.getValue())) {
    // 此时的 Scene 临时切换为 downstream_egress，并拥有独立的 spanId
    paymentClient.preDeduct(req);
}
// 执行完毕，自动且精准地恢复回 upstream_ingress 的上下文
log.info("外部接口调用完毕");
```

### 2.4 异步跨线程透传利器 (LogTracer)
对于多线程异步场景，SDK 提供了 `LogTracer.wrap()` 包装器。它会在主线程向线程池提交任务的瞬间，**抓取主线程的 MDC 内存快照**，而在子线程真正开始执行时再把快照进行恢复，执行完毕后进行安全清理。彻底解决了多线程环境下的链路追踪断层问题。
```java
executor.submit(LogTracer.wrap(() -> {
    // 自动继承主线程的 traceId 和全部业务上下文，实现无缝传递！
    log.info("异步处理订单逻辑");
}));
```

---

## 3. 按需接管与高性能渲染过滤引擎

为了解决第三方框架日志（如 Spring Logo、Tomcat 启动日志、HikariCP 数据源心跳等）造成的视觉干扰和带宽浪费，SDK 摒弃了传统的全局强制替换方案，实现了一套极度智能的日志按需接管过滤引擎。

### 3.1 动态 Layout 降级呈现
我们在 Logback 中不进行硬编码隔离，而是统一挂载自定义的 `StructuredLayout`。
在渲染每一条日志时，`StructuredLayout` 会检查当前日志的源头（即 Logger Name，通常是类名的全限定名）：
1. **符合业务匹配规则**：渲染为携带完整链路信息的 JSON 结构化格式。
2. **非业务/第三方框架组件**：自动降级为 Spring Boot 原生的、带颜色高亮的 `PatternLayout`（纯文本格式），原样输出至控制台，保证最佳开发体验。

### 3.2 灵活匹配规则 (basePackage & @MonitorLog)
支持两种粒度的精准接管：
- **基础包级别匹配**：通过在 `application.yml` 中全局配置 `logging.sdk.basePackage=com.dolbyhub`，该包下的所有类及其子类会自动应用 JSON 格式化机制。
- **注解级别兜底匹配**：对于包外的某个特殊处理类，只需在其类上打上 `@MonitorLog` 注解，它的日志同样会被 SDK 强力接管。

### 3.3 O(1) 极致性能反射缓存
判断注解通常需要使用 `Class.forName().isAnnotationPresent()`，这是一项极高开销的底层反射操作。如果每打印一行日志都反射一次，会导致应用性能暴跌。
因此 SDK 内部巧妙引入了基于 `ConcurrentHashMap<String, Boolean>` 的缓存机制。只有当某一个特定的类**第一次打印日志时**，才会触发一次微不足道的反射检查。随后这该类产生的成千上万条日志，均以 $O(1)$ 的时间复杂度直接命中内存标记。面对十万级 QPS 高并发，对应用的吞吐量性能毫无影响。

---

## 4. 日志统一收集与无损远程上报

基于相同的高性能按需拦截规则，`RemoteReportAppender` 在应用内存中执行严格过滤，只有纯粹的核心业务日志才会被允许上传。

- **空间换时间的批量处理机制**：拦截后的日志并不直接发往网络，而是暂时放入基于内存的缓冲池（`Buffer`）。当积累到指定的阈值 `remoteBatchSize`（默认 100 条）时，再利用 `OkHttp` 开启异步线程一次性发起 HTTP `POST` 请求批量上报。
- **降本增效**：这一举措极大减轻了主业务流程因为写日志而被阻塞的概率，并充分复用了 TCP 连接池资源，显著降低了日志收集服务器和应用自身所占用的网络带宽开销。
