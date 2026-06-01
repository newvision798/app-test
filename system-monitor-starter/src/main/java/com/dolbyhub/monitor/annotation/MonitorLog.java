package com.dolbyhub.monitor.annotation;

import java.lang.annotation.*;

/**
 * 标注在类上，表示该类的所有日志将被系统监控 SDK 接管并格式化为 JSON 输出。
 *
 * @author dashan
 */
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface MonitorLog {
}
