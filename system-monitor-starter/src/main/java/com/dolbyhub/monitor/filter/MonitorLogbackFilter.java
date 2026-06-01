package com.dolbyhub.monitor.filter;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import com.dolbyhub.monitor.appender.LogFilterMatcher;

/**
 * MonitorLogbackFilter
 *
 * @author dashan
 */
public class MonitorLogbackFilter extends Filter<ILoggingEvent> {
    private String basePackage = "";

    @Override
    public FilterReply decide(ILoggingEvent event) {
        if (LogFilterMatcher.isTargetLog(event.getLoggerName(), this.basePackage)) {
            return FilterReply.NEUTRAL;
        }
        return FilterReply.DENY;
    }

    public void setBasePackage(String basePackage) {
        this.basePackage = basePackage;
    }
}
