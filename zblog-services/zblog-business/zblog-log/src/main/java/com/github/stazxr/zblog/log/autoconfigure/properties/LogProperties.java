package com.github.stazxr.zblog.log.autoconfigure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 切面日志自动装配
 *
 * @author SunTao
 * @since 2022-06-20
 */
@ConfigurationProperties(prefix = LogProperties.CONFIG_PREFIX)
public class LogProperties {
    /** 管理端动态策略，使用不可变快照整体替换。 */
    private volatile Map<String, Integer> policy = Collections.emptyMap();

    /** @param values 已校验的日志策略 */
    public void setPolicy(java.util.Map<String, Integer> values) {
        policy = new HashMap<>(values);
    }

    /**
     * @param name 配置项
     * @param fallback 未配置时的默认值
     * @return 当前策略值
     */
    public int option(String name, int fallback) {
        return policy.getOrDefault(name, fallback);
    }

    static final String CONFIG_PREFIX = "zblog.aop-log";

    /**
     * 是否启用切面日志
     */
    private boolean enabled = true;

    /**
     * 是否开启异步日志写入
     */
    private boolean async = true;

    /**
     * 是否记录参数
     */
    private volatile boolean recordParam = true;

    /**
     * 是否记录返回值（建议关闭）
     */
    private volatile boolean recordResult = false;

    /**
     * 最大参数长度
     */
    private volatile int maxParamLength = 65535;

    /**
     * 最大返回长度
     */
    private volatile int maxResultLength = 65535;


    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isAsync() {
        return async;
    }

    public void setAsync(boolean async) {
        this.async = async;
    }

    public boolean isRecordParam() {
        return recordParam;
    }

    public void setRecordParam(boolean recordParam) {
        this.recordParam = recordParam;
    }

    public boolean isRecordResult() {
        return recordResult;
    }

    public void setRecordResult(boolean recordResult) {
        this.recordResult = recordResult;
    }

    public int getMaxParamLength() {
        return maxParamLength;
    }

    public void setMaxParamLength(int maxParamLength) {
        this.maxParamLength = maxParamLength;
    }

    public int getMaxResultLength() {
        return maxResultLength;
    }

    public void setMaxResultLength(int maxResultLength) {
        this.maxResultLength = maxResultLength;
    }
}
