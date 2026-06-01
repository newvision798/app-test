package com.dolbyhub.monitor.context;

import com.dolbyhub.monitor.context.LogContext;
import com.dolbyhub.monitor.context.Span;
import java.util.Map;
import java.util.concurrent.Callable;

/**
 * LogTracer
 *
 * @author dashan
 */

public class LogTracer {
    public static void run(String scene, Runnable task) {
        LogContext.createRoot(scene, null, null);
        try {
            task.run();
        }
        finally {
            LogContext.clear();
        }
    }

    public static <T> T call(String scene, Callable<T> task) throws Exception {
        LogContext.createRoot(scene, null, null);
        try {
            T t = task.call();
            return t;
        }
        finally {
            LogContext.clear();
        }
    }

    public static Span span(String kind) {
        return new Span(kind);
    }

    public static Runnable wrap(Runnable task) {
        Map<String, String> snapshot = LogContext.getSnapshot();
        return () -> {
            LogContext.restoreSnapshot(snapshot);
            try {
                task.run();
            }
            finally {
                LogContext.clear();
            }
        };
    }
}
