package com.dolbyhub.monitor.storage;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 静态桥接层：解决 Logback 启动极早（早于 Spring Context）的问题。
 *
 * @author dashan
 */
public class LogStorageManager {
    
    // 默认使用内存存储
    private static final AtomicReference<LogStorage> storageRef = new AtomicReference<>(new InMemoryLogStorage());

    /**
     * 由 WebUIAppender 调用，异步/同步保存日志
     */
    public static void save(Map<String, Object> log) {
        LogStorage storage = storageRef.get();
        if (storage != null) {
            storage.save(log);
        }
    }

    /**
     * 更换存储引擎（当 Spring Boot 发现用户提供了自定义的 LogStorage Bean 时调用）
     * 并且会自动将内存里积压的早期日志刷入新的存储引擎中
     */
    public static void setStorage(LogStorage newStorage) {
        if (newStorage == null) return;
        
        LogStorage oldStorage = storageRef.getAndSet(newStorage);
        
        // 如果旧的是内存存储，新的是别的（如 DB），把旧的日志全部冲刷给新的
        if (oldStorage instanceof InMemoryLogStorage && !(newStorage instanceof InMemoryLogStorage)) {
            InMemoryLogStorage memoryStorage = (InMemoryLogStorage) oldStorage;
            for (Map<String, Object> log : memoryStorage.flushAll()) {
                newStorage.save(log);
            }
        }
    }

    /**
     * 获取当前的存储引擎
     */
    public static LogStorage getStorage() {
        return storageRef.get();
    }
}
