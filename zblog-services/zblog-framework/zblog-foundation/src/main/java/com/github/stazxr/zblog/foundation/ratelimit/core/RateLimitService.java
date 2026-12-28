package com.github.stazxr.zblog.foundation.ratelimit.core;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * 限流服务
 *
 * @author SunTao
 * @since 2025-02-09
 */
public class RateLimitService {
    private final StringRedisTemplate redisTemplate;

    private final DefaultRedisScript<Long> script;

    public RateLimitService(StringRedisTemplate redisTemplate, DefaultRedisScript<Long> script) {
        this.redisTemplate = redisTemplate;
        this.script = script;
    }

    /**
     * 尝试获取限流许可
     */
    public boolean tryAcquire(String key, int time, int count) {
        return tryAcquire(Collections.singletonList(key), time, count);
    }

    /**
     * 同一请求的各维度全部通过才计数
     */
    public boolean tryAcquire(List<String> keys, int time, int count) {
        if (time <= 0 || count <= 0) {
            throw new IllegalArgumentException("限流时间和次数必须为正数");
        }
        if (keys.isEmpty()) {
            return true;
        }
        long now = System.currentTimeMillis();

        // 执行 Lua
        Long result = redisTemplate.execute(
                script,
                keys,
                String.valueOf(now),
                String.valueOf(time * 1000L),
                String.valueOf(count),
                UUID.randomUUID().toString()
        );

        return result != null && result == 1;
    }
}
