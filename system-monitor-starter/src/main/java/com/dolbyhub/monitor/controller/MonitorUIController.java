package com.dolbyhub.monitor.controller;

import com.dolbyhub.monitor.storage.LogStorage;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * 监控 UI 控制器
 *
 * @author dashan
 */
@RestController
@RequestMapping("/monitor")
public class MonitorUIController {

    private final LogStorage logStorage;

    public MonitorUIController(LogStorage logStorage) {
        this.logStorage = logStorage;
    }

    @GetMapping(value = "/ui", produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<String> ui() {
        try {
            Resource resource = new ClassPathResource("META-INF/monitor-ui/index.html");
            String html = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            return ResponseEntity.ok(html);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("<h1>Monitor UI not found</h1>");
        }
    }

    @GetMapping("/api/logs")
    public ResponseEntity<List<Map<String, Object>>> getLogs() {
        // 默认拉取最新的 1000 条日志
        List<Map<String, Object>> logs = logStorage.query(1000);
        return ResponseEntity.ok(logs);
    }
}
