package com.dolbyhub.monitor.appender;

import com.dolbyhub.monitor.annotation.MonitorLog;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LogFilterMatcher
 *
 * @author dashan
 */
public class LogFilterMatcher {
    private static final Map<String, Boolean> loggerCache = new ConcurrentHashMap<>();

    public static boolean isTargetLog(String loggerName, String basePackage) {
        if (basePackage != null && !basePackage.trim().isEmpty()) {
            if (loggerName.startsWith(basePackage.trim())) {
                return true;
            }
        }
        return loggerCache.computeIfAbsent(loggerName, name -> {
            try {
                Class<?> clazz = Class.forName(name);
                return clazz.isAnnotationPresent(MonitorLog.class);
            } catch (Throwable t) {
                return false;
            }
        });
    }
}
