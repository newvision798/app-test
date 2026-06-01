package com.dolbyhub.monitor.config;

import com.dolbyhub.monitor.controller.MonitorUIController;
import com.dolbyhub.monitor.storage.InMemoryLogStorage;
import com.dolbyhub.monitor.storage.LogStorage;
import com.dolbyhub.monitor.storage.LogStorageManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Monitor UI 自动配置类
 *
 * @author dashan
 */
@Configuration
@ConditionalOnProperty(prefix = "logging.sdk.ui", name = "enabled", havingValue = "true", matchIfMissing = true)
public class MonitorUIAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LogStorage logStorage() {
        return new InMemoryLogStorage();
    }

    @Bean
    public MonitorUIController monitorUIController(LogStorage logStorage) {
        // 将 Spring 管理的 Storage 注入到全局 Manager 中
        LogStorageManager.setStorage(logStorage);
        return new MonitorUIController(logStorage);
    }
}
