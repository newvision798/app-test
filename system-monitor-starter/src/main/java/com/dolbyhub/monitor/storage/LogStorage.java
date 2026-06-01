package com.dolbyhub.monitor.storage;

import java.util.List;
import java.util.Map;

/**
 * LogStorage 日志存储层 SPI 接口
 * 允许应用自行实现此接口来将日志推送到 MySQL、ES 等。
 *
 * @author dashan
 */
public interface LogStorage {
    
    /**
     * 保存单条日志
     * @param log 日志数据
     */
    void save(Map<String, Object> log);

    /**
     * 查询最新的日志
     * @param limit 限制条数
     * @return 日志列表
     */
    List<Map<String, Object>> query(int limit);
    
    /**
     * 清空存储（可选实现）
     */
    default void clear() {}
}
