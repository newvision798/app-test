package com.dolbyhub.monitor.context;

import java.util.Map;
import java.util.UUID;
import org.slf4j.MDC;

/**
 * LogContext
 *
 * @author dashan
 */

public class LogContext {
    private static final String TRACE_ID = "traceId";
    private static final String SPAN_ID = "spanId";
    private static final String PARENT_SPAN_ID = "parentSpanId";
    private static final String SCENE = "scene";
    private static final String PATH = "path";
    private static final String METHOD = "method";
    private static final String START_TIME = "startTime";

    public static void createRoot(String scene, String path, String method) {
        LogContext.clear();
        MDC.put((String)TRACE_ID, (String)LogContext.generateTraceId());
        MDC.put((String)SCENE, (String)scene);
        MDC.put((String)PATH, (String)path);
        MDC.put((String)METHOD, (String)method);
        MDC.put((String)START_TIME, (String)String.valueOf(System.currentTimeMillis()));
    }

    public static void createRootWithTraceId(String traceId, String scene, String path, String method) {
        LogContext.clear();
        MDC.put((String)TRACE_ID, (String)(traceId != null ? traceId : LogContext.generateTraceId()));
        MDC.put((String)SCENE, (String)scene);
        MDC.put((String)PATH, (String)path);
        MDC.put((String)METHOD, (String)method);
        MDC.put((String)START_TIME, (String)String.valueOf(System.currentTimeMillis()));
    }

    public static Map<String, String> getSnapshot() {
        return MDC.getCopyOfContextMap();
    }

    public static void restoreSnapshot(Map<String, String> snapshot) {
        if (snapshot != null) {
            MDC.setContextMap(snapshot);
        }
    }

    public static String getTraceId() {
        return MDC.get((String)TRACE_ID);
    }

    public static String getScene() {
        return MDC.get((String)SCENE);
    }

    public static Long getStartTime() {
        String st = MDC.get((String)START_TIME);
        return st != null ? Long.valueOf(Long.parseLong(st)) : null;
    }

    public static void clear() {
        MDC.clear();
    }

    private static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
