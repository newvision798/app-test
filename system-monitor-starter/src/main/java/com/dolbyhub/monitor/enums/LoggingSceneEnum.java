package com.dolbyhub.monitor.enums;

/**
 * LoggingSceneEnum
 *
 * @author dashan
 */

public enum LoggingSceneEnum {
    UPSTREAM_INGRESS("upstream_ingress"),
    DOWNSTREAM_EGRESS("downstream_egress"),
    INTERNAL("internal"),
    SCHEDULED("scheduled"),
    MQ_CONSUME("mq_consume"),
    MQ_PRODUCE("mq_produce"),
    ASYNC_TASK("async_task");

    private final String value;

    private LoggingSceneEnum(String value) {
        this.value = value;
    }

    public String getValue() {
        return this.value;
    }
}
