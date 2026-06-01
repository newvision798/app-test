package com.dolbyhub.monitor.context;

import com.dolbyhub.monitor.context.LogContext;
import org.slf4j.MDC;

/**
 * Span
 *
 * @author dashan
 */

public class Span
implements AutoCloseable {
    private final String previousScene;
    private final String previousSpanId;
    private final String spanId = Long.toHexString(System.nanoTime());
    private final long startTime;

    public Span(String kind) {
        this.previousScene = LogContext.getScene();
        this.previousSpanId = MDC.get((String)"spanId");
        this.startTime = System.currentTimeMillis();
        MDC.put((String)"scene", (String)kind);
        MDC.put((String)"spanId", (String)this.spanId);
        if (this.previousSpanId != null) {
            MDC.put((String)"parentSpanId", (String)this.previousSpanId);
        }
        MDC.put((String)"spanStartTime", (String)String.valueOf(this.startTime));
    }

    public long getDurationMs() {
        return System.currentTimeMillis() - this.startTime;
    }

    @Override
    public void close() {
        if (this.previousScene != null) {
            MDC.put((String)"scene", (String)this.previousScene);
        } else {
            MDC.remove((String)"scene");
        }
        if (this.previousSpanId != null) {
            MDC.put((String)"spanId", (String)this.previousSpanId);
        } else {
            MDC.remove((String)"spanId");
        }
        MDC.remove((String)"parentSpanId");
        MDC.remove((String)"spanStartTime");
    }
}
