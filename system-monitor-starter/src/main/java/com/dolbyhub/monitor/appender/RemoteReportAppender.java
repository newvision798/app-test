package com.dolbyhub.monitor.appender;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import com.dolbyhub.monitor.annotation.MonitorLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RemoteReportAppender
 *
 * @author dashan
 */
public class RemoteReportAppender extends UnsynchronizedAppenderBase<ILoggingEvent> {
    private HttpTransport transport;
    private String remoteUrl;
    private int batchSize = 100;
    private String service = "unknown";
    private String env = "unknown";
    private String basePackage = "";
    
    private final List<Map<String, Object>> buffer = new ArrayList<>();

    @Override
    public void start() {
        this.transport = new HttpTransport(this.remoteUrl);
        super.start();
    }

    @Override
    protected void append(ILoggingEvent event) {
        if (!LogFilterMatcher.isTargetLog(event.getLoggerName(), this.basePackage)) {
            return;
        }
        
        Map<String, Object> log = this.buildLogMap(event);
        this.buffer.add(log);
        if (this.buffer.size() >= this.batchSize) {
            this.flush();
        }
    }

    private void flush() {
        if (this.buffer.isEmpty()) {
            return;
        }
        try {
            this.transport.sendBatch(new ArrayList<>(this.buffer));
            this.buffer.clear();
        } catch (Exception e) {
            this.addError("Remote report failed", e);
        }
    }

    @Override
    public void stop() {
        this.flush();
        super.stop();
    }

    public void setRemoteUrl(String url) {
        this.remoteUrl = url;
    }

    public void setBatchSize(int batchSize) {
        this.batchSize = batchSize;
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

    private Map<String, Object> buildLogMap(ILoggingEvent event) {
        return LogDataBuilder.buildLogData(event, this.service, this.env);
    }
}
