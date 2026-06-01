package com.dolbyhub.monitor.appender;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import com.dolbyhub.monitor.storage.LogStorageManager;

import java.util.Map;

/**
 * WebUIAppender
 * 专门用于将核心日志推送到 UI 存储抽象层
 *
 * @author dashan
 */
public class WebUIAppender extends AppenderBase<ILoggingEvent> {

    private String service;
    private String env;
    private String basePackage;

    @Override
    protected void append(ILoggingEvent event) {
        // 只拦截属于目标包或带有 @MonitorLog 注解的类
        if (LogFilterMatcher.isTargetLog(event.getLoggerName(), this.basePackage)) {
            // 构建结构化的 Log 数据
            Map<String, Object> log = LogDataBuilder.buildLogData(event, this.service, this.env);
            
            // 提交给存储层
            LogStorageManager.save(log);
        }
    }

    public void setService(String service) {
        this.service = service;
    }

    public void setEnv(String env) {
        this.env = env;
    }

    public void setBasePackage(String basePackage) {
        this.basePackage = basePackage;
    }
}
