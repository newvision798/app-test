package com.dolbyhub.monitor.filter;

import com.dolbyhub.monitor.config.LogProperties;
import com.dolbyhub.monitor.context.LogContext;
import com.dolbyhub.monitor.enums.LoggingSceneEnum;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * LogFilter
 *
 * @author dashan
 */

public class LogFilter
extends OncePerRequestFilter {
    private final LogProperties properties;

    public LogFilter(LogProperties properties) {
        this.properties = properties;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String traceId = request.getHeader(this.properties.getTraceIdHeader());
        if (traceId == null || traceId.isEmpty()) {
            traceId = UUID.randomUUID().toString().replace("-", "");
        }
        LogContext.createRootWithTraceId(traceId, LoggingSceneEnum.UPSTREAM_INGRESS.getValue(), request.getRequestURI(), request.getMethod());
        try {
            if (this.properties.isResponseTraceIdEnabled()) {
                response.setHeader(this.properties.getTraceIdHeader(), traceId);
            }
            chain.doFilter((ServletRequest)request, (ServletResponse)response);
        }
        finally {
            LogContext.clear();
        }
    }
}
