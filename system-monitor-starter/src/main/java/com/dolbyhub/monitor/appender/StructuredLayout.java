package com.dolbyhub.monitor.appender;

import ch.qos.logback.classic.PatternLayout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.LayoutBase;
import com.dolbyhub.monitor.annotation.MonitorLog;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * StructuredLayout
 *
 * @author dashan
 */
public class StructuredLayout extends LayoutBase<ILoggingEvent> {
    private final ObjectMapper mapper = new ObjectMapper();
    private String service = "unknown";
    private String env = "unknown";
    private String basePackage = "";
    
    private PatternLayout fallbackLayout;

    @Override
    public void start() {
        fallbackLayout = new PatternLayout();
        fallbackLayout.setPattern("%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %highlight(%-5level) %cyan(%logger{50}:%L) - %msg%n");
        fallbackLayout.setContext(getContext());
        fallbackLayout.start();
        super.start();
    }

    @Override
    public String doLayout(ILoggingEvent event) {
        if (LogFilterMatcher.isTargetLog(event.getLoggerName(), this.basePackage)) {
            Map<String, Object> log = LogDataBuilder.buildLogData(event, this.service, this.env);
            try {
                return this.mapper.writeValueAsString(log) + "\n";
            } catch (Exception e) {
                return "{\"error\":\"json_serialize_failed\"}\n";
            }
        }
        return fallbackLayout.doLayout(event);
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
