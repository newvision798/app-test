package com.dolbyhub.monitor.appender;

import ch.qos.logback.classic.spi.ILoggingEvent;
import java.net.InetAddress;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.MDC;

/**
 * LogDataBuilder
 *
 * @author dashan
 */

public class LogDataBuilder {
    public static Map<String, Object> buildLogData(ILoggingEvent event, String service, String env) {
        LinkedHashMap<String, Object> log = new LinkedHashMap<String, Object>();
        log.put("timestamp", Instant.ofEpochMilli(event.getTimeStamp()).toString());
        log.put("level", event.getLevel().toString());
        log.put("message", event.getFormattedMessage());
        log.put("traceId", MDC.get((String)"traceId"));
        log.put("spanId", MDC.get((String)"spanId"));
        log.put("parentSpanId", MDC.get((String)"parentSpanId"));
        log.put("scene", MDC.get((String)"scene"));
        log.put("path", MDC.get((String)"path"));
        log.put("method", MDC.get((String)"method"));
        String spanStart = MDC.get((String)"spanStartTime");
        if (spanStart != null) {
            log.put("duration_ms", System.currentTimeMillis() - Long.parseLong(spanStart));
        } else {
            String traceStart = MDC.get((String)"startTime");
            if (traceStart != null) {
                log.put("duration_ms", System.currentTimeMillis() - Long.parseLong(traceStart));
            }
        }
        log.put("host", LogDataBuilder.getHostname());
        log.put("service", service);
        log.put("env", env);
        log.put("thread", event.getThreadName());
        if (event.getThrowableProxy() != null) {
            log.put("error", event.getThrowableProxy().getMessage());
        }
        return log;
    }

    private static String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        }
        catch (Exception e) {
            return "unknown";
        }
    }
}
