package com.github.stazxr.zblog.foundation.mask.core;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 在 HTTP JSON 响应中忽略该字段，任何角色均不可查看。
 * 不影响请求反序列化、缓存及日志，日志脱敏请配合 {@link FieldMask} 使用。
 *
 * @author SunTao
 * @since 2026-12-22
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface ResponseIgnore {
}
