package com.github.stazxr.zblog.foundation.idempotence;

import com.github.stazxr.zblog.foundation.cache.Cache;
import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;
import com.github.stazxr.zblog.foundation.exception.SystemException;
import com.github.stazxr.zblog.foundation.exception.code.CommonErrorCode;
import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import com.github.stazxr.zblog.foundation.exception.code.ErrorCodeUtils;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.expression.MethodBasedEvaluationContext;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * 幂等切面
 *
 * @author SunTao
 * @since 2026-02-02
 */
@Aspect
@Component
@RequiredArgsConstructor
public class IdempotentAspect {
    private static final String KEY_PREFIX = "idempotent:";

    private final DefaultParameterNameDiscoverer names = new DefaultParameterNameDiscoverer();
    private final SpelExpressionParser parser = new SpelExpressionParser();

    @Around("@annotation(idempotent)")
    public Object around(ProceedingJoinPoint joinPoint, Idempotent idempotent) throws Throwable {
        String key = buildKey(joinPoint, idempotent.key());
        String cacheKey = KEY_PREFIX + key;

        Cache.toPositiveMillis(idempotent.expire(), idempotent.timeUnit());
        String owner = UUID.randomUUID().toString();
        Boolean success = GlobalCache.setIfAbsent(cacheKey, owner, idempotent.expire(), idempotent.timeUnit());
        if (!Boolean.TRUE.equals(success)) {
            // 已执行或处理中
            String message = idempotent.message();
            ErrorCode errorCode = CommonErrorCode.SBASEA001;
            if (message != null) {
                errorCode = ErrorCodeUtils.of(message);
            }
            throw new IdempotentException(errorCode);
        }

        try {
            // 正常执行目标方法
            return joinPoint.proceed();
        } catch (Throwable ex) {
            // 如果执行失败，释放幂等锁
            try {
                GlobalCache.removeIfEquals(cacheKey, owner);
            } catch (RuntimeException releaseFailure) {
                ex.addSuppressed(releaseFailure);
            }
            throw ex;
        }
    }

    /**
     * 构建幂等 key
     */
    private String buildKey(ProceedingJoinPoint joinPoint, String spelKey) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Object target = joinPoint.getTarget();
            Class<?> type = target == null ? signature.getDeclaringType() : AopUtils.getTargetClass(target);
            Method method = AopUtils.getMostSpecificMethod(signature.getMethod(), type);

            Object rootObject = target == null ? type : target;
            EvaluationContext context = new MethodBasedEvaluationContext(rootObject, method, joinPoint.getArgs(), names);
            context.setVariable("_c", type.getName());
            context.setVariable("_m", method.getName());

            String value = parser.parseExpression(spelKey).getValue(context, String.class);
            if (value == null || value.trim().isEmpty()) {
                throw new IllegalArgumentException("Idempotent key cannot be empty");
            }
            return value;
        } catch (Exception e) {
            throw new SystemException("Idempotent key parse failed", e);
        }
    }
}
