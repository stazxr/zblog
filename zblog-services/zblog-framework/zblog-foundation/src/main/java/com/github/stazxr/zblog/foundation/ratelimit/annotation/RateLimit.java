package com.github.stazxr.zblog.foundation.ratelimit.annotation;

import com.github.stazxr.zblog.foundation.ratelimit.core.RateLimitFallback;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解
 *
 * @author SunTao
 * @since 2025-02-09
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimit {
    /**
     * 时间窗口（秒）
     */
    int time();

    /**
     * 最大访问次数
     */
    int count();

    /**
     * 提示消息
     */
    String message() default "";

    /**
     * 是否启用 IP 限流
     */
    boolean enableIp() default false;

    /**
     * 是否启用用户限流
     */
    boolean enableUser() default false;

    /**
     * 是否启用整个接口共享的额度。仅按 IP 或用户计数时须显式关闭
     */
    boolean enableApi() default true;

    /**
     * 限流降级策略
     *
     * @return 默认拒绝
     */
    RateLimitFallback fallback() default RateLimitFallback.REJECT;

    /**
     * 限流服务异常时是否拒绝请求，默认沿用原有的放行策略
     */
    boolean failClosed() default false;
}
