package com.dolbyhub.monitor.config;

import com.dolbyhub.monitor.config.LogProperties;
import com.dolbyhub.monitor.filter.LogFilter;
import jakarta.servlet.Filter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * LogAutoConfiguration
 *
 * @author dashan
 */

@Configuration
@ConditionalOnWebApplication
@EnableConfigurationProperties(value={LogProperties.class})
@ConditionalOnProperty(prefix="logging.sdk", name={"enabled"}, havingValue="true", matchIfMissing=true)
public class LogAutoConfiguration {
    private final LogProperties properties;

    public LogAutoConfiguration(LogProperties properties) {
        this.properties = properties;
    }

    @Bean
    public FilterRegistrationBean<LogFilter> logFilter() {
        FilterRegistrationBean bean = new FilterRegistrationBean();
        bean.setFilter((Filter)new LogFilter(this.properties));
        bean.addUrlPatterns(new String[]{"/*"});
        bean.setOrder(Integer.MIN_VALUE);
        return bean;
    }
}
