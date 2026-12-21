package com.github.stazxr.zblog.foundation.mask.filter;

import com.alibaba.fastjson2.annotation.JSONField;
import com.github.stazxr.zblog.foundation.mask.MaskScene;
import com.github.stazxr.zblog.foundation.mask.MaskType;
import com.github.stazxr.zblog.foundation.mask.core.FieldMask;
import com.github.stazxr.zblog.foundation.mask.core.ResponseIgnore;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import org.springframework.lang.NonNull;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

/**
 * 仅用于 HTTP 响应，明文授权不影响日志脱敏
 *
 * @author SunTao
 * @since 2026-12-21
 */
public class ResponseMaskFilter extends MaskFilter {
    /** 按实际响应类型缓存忽略字段，包含父类声明的字段 */
    private static final ClassValue<Set<String>> IGNORED_FIELDS = new ClassValue<Set<String>>() {
        @Override
        protected Set<String> computeValue(@NonNull Class<?> type) {
            Set<String> names = new HashSet<>();
            for (Class<?> current = type; current != null; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    FieldMask mask = field.getAnnotation(FieldMask.class);
                    if (field.isAnnotationPresent(ResponseIgnore.class) || (mask != null && mask.type() == MaskType.PASSWORD)) {
                        names.add(field.getName());
                        JSONField jsonField = field.getAnnotation(JSONField.class);
                        if (jsonField != null && !jsonField.name().isEmpty()) {
                            names.add(jsonField.name());
                        }
                    }
                }
            }
            return names;
        }
    };

    /** 忽略标记字段及密码字段，优先于明文授权。 */
    public boolean includeField(Object object, String name, Object value) {
        return !IGNORED_FIELDS.get(object.getClass()).contains(name);
    }

    @Override
    protected boolean shouldMask(FieldMask mask) {
        return mask.scene() != MaskScene.LOG && !SecurityUtils.hasAnyRole(mask.roles())
                && !SecurityUtils.hasAnyPermission(mask.permission());
    }
}
