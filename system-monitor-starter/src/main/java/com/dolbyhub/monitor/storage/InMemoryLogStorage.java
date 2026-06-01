package com.dolbyhub.monitor.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedDeque;

/**
 * 默认的内存日志存储（FIFO有界队列）
 *
 * @author dashan
 */
public class InMemoryLogStorage implements LogStorage {

    private final ConcurrentLinkedDeque<Map<String, Object>> buffer = new ConcurrentLinkedDeque<>();
    private final int capacity;

    public InMemoryLogStorage() {
        this(1000); // 默认最多保留 1000 条，防止 OOM
    }

    public InMemoryLogStorage(int capacity) {
        this.capacity = capacity;
    }

    @Override
    public void save(Map<String, Object> log) {
        if (buffer.size() >= capacity) {
            buffer.pollFirst(); // 移除最老的一条
        }
        buffer.offerLast(log);
    }

    @Override
    public List<Map<String, Object>> query(int limit) {
        List<Map<String, Object>> result = new ArrayList<>();
        // 从最新的开始遍历（队尾）
        int count = 0;
        var iterator = buffer.descendingIterator();
        while (iterator.hasNext() && count < limit) {
            result.add(iterator.next());
            count++;
        }
        return result;
    }

    @Override
    public void clear() {
        buffer.clear();
    }
    
    // 用于在替换存储介质时，将内存中的日志无损刷出
    public List<Map<String, Object>> flushAll() {
        List<Map<String, Object>> result = new ArrayList<>(buffer);
        buffer.clear();
        return result;
    }
}
