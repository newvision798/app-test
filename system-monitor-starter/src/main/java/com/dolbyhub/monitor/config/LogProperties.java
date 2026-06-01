package com.dolbyhub.monitor.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * LogProperties
 *
 * @author dashan
 */

@ConfigurationProperties(prefix="logging.sdk")
public class LogProperties {
    private boolean enabled = true;
    private String basePackage = "";
    private String service = "unknown";
    private String env = "unknown";
    private String traceIdHeader = "X-Trace-Id";
    private boolean responseTraceIdEnabled = true;
    private boolean consoleEnabled = true;
    private boolean remoteEnabled = false;
    private String remoteUrl = "http://localhost:8080/api/collect";
    private int remoteBatchSize = 100;
    private boolean logstashEnabled = false;
    private String logstashDestination = "127.0.0.1:5000";
    private boolean uiEnabled = true;

    public String getBasePackage() {
        return this.basePackage;
    }

    public void setBasePackage(String basePackage) {
        this.basePackage = basePackage;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getService() {
        return this.service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getEnv() {
        return this.env;
    }

    public void setEnv(String env) {
        this.env = env;
    }

    public String getTraceIdHeader() {
        return this.traceIdHeader;
    }

    public void setTraceIdHeader(String traceIdHeader) {
        this.traceIdHeader = traceIdHeader;
    }

    public boolean isResponseTraceIdEnabled() {
        return this.responseTraceIdEnabled;
    }

    public void setResponseTraceIdEnabled(boolean responseTraceIdEnabled) {
        this.responseTraceIdEnabled = responseTraceIdEnabled;
    }

    public boolean isConsoleEnabled() {
        return this.consoleEnabled;
    }

    public void setConsoleEnabled(boolean consoleEnabled) {
        this.consoleEnabled = consoleEnabled;
    }

    public boolean isRemoteEnabled() {
        return this.remoteEnabled;
    }

    public void setRemoteEnabled(boolean remoteEnabled) {
        this.remoteEnabled = remoteEnabled;
    }

    public String getRemoteUrl() {
        return this.remoteUrl;
    }

    public void setRemoteUrl(String remoteUrl) {
        this.remoteUrl = remoteUrl;
    }

    public int getRemoteBatchSize() {
        return this.remoteBatchSize;
    }

    public void setRemoteBatchSize(int remoteBatchSize) {
        this.remoteBatchSize = remoteBatchSize;
    }

    public boolean isLogstashEnabled() {
        return logstashEnabled;
    }

    public void setLogstashEnabled(boolean logstashEnabled) {
        this.logstashEnabled = logstashEnabled;
    }

    public String getLogstashDestination() {
        return logstashDestination;
    }

    public void setLogstashDestination(String logstashDestination) {
        this.logstashDestination = logstashDestination;
    }

    public boolean isUiEnabled() {
        return uiEnabled;
    }

    public void setUiEnabled(boolean uiEnabled) {
        this.uiEnabled = uiEnabled;
    }
}
