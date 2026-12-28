package com.github.stazxr.zblog.foundation.mask.filter;

import com.alibaba.fastjson2.filter.ValueFilter;
import com.github.stazxr.zblog.foundation.mask.MaskScene;
import com.github.stazxr.zblog.foundation.mask.MaskUtil;
import com.github.stazxr.zblog.foundation.mask.core.FieldMask;
import com.alibaba.fastjson2.annotation.JSONField;
import org.springframework.lang.NonNull;

import java.lang.reflect.Field;
import java.util.*;

/**
 * JSON desensitization filter implementation.
 * <p>
 * This class implements the {@link com.alibaba.fastjson2.filter.ValueFilter} interface
 * to desensitize sensitive data in JSON.
 * </p>
 *
 * @author SunTao
 * @since 2024-05-16
 */
public class MaskFilter implements ValueFilter {
    /**
     * Processes field values in JSON.
     *
     * @param obj   Object
     * @param name  Field name
     * @param value Field value
     * @return Processed field value
     */
    @Override
    public Object apply(Object obj, String name, Object value) {
        if (value != null && obj != null) {
            try {
                FieldMask mask = getFieldMask(obj, name);
                if (mask != null && shouldMask(mask)) {
                    return doMaskValue(mask, value);
                }
            } catch (Exception e) {
                return "***error***";
            }
        }

        return value;
    }

    private static final ClassValue<Map<String, FieldMask>> FIELD_MASKS = new ClassValue<Map<String, FieldMask>>() {
        @Override
        protected Map<String, FieldMask> computeValue(@NonNull Class<?> type) {
            Map<String, FieldMask> masks = new HashMap<>();
            for (Class<?> current = type; current != null; current = current.getSuperclass()) {
                for (Field field : current.getDeclaredFields()) {
                    FieldMask mask = field.getAnnotation(FieldMask.class);
                    if (mask != null) {
                        masks.putIfAbsent(field.getName(), mask);
                        JSONField alias = field.getAnnotation(JSONField.class);
                        if (alias != null && !alias.name().isEmpty()) {
                            masks.putIfAbsent(alias.name(), mask);
                        }
                    }
                }
            }
            return masks;
        }
    };

    protected FieldMask getFieldMask(Object object, String name) {
        return FIELD_MASKS.get(object.getClass()).get(name);
    }

    protected boolean shouldMask(FieldMask mask) {
        return mask.scene() != MaskScene.RESPONSE;
    }

    /**
     * Performs desensitization operation on field value.
     *
     * @param fieldMask Field desensitization annotation
     * @param value     Field value
     * @return Desensitized field value
     */
    protected Object doMaskValue(FieldMask fieldMask, Object value) {
        return maskValue(fieldMask, value, new IdentityHashMap<>());
    }

    /** 仅检测当前递归路径，重复引用仍正常脱敏，不修改原始数据。 */
    private Object maskValue(FieldMask mask, Object value, IdentityHashMap<Object, Boolean> path) {
        if (value instanceof CharSequence) {
            return MaskUtil.desensitized(value.toString(), mask.type());
        }
        if (!(value instanceof Collection || value instanceof Map || value instanceof Object[])) {
            return value;
        }
        if (path.size() >= 64 || path.put(value, Boolean.TRUE) != null) {
            return "***";
        }
        try {
            if (value instanceof Map) {
                Map<Object, Object> result = new LinkedHashMap<>();
                ((Map<?, ?>) value).forEach((key, item) -> result.put(key, maskValue(mask, item, path)));
                return result;
            }
            Collection<?> items = value instanceof Object[] ? Arrays.asList((Object[]) value) : (Collection<?>) value;
            List<Object> result = new ArrayList<>(items.size());
            for (Object item : items) {
                result.add(maskValue(mask, item, path));
            }
            return result;
        } finally {
            path.remove(value);
        }
    }
}
