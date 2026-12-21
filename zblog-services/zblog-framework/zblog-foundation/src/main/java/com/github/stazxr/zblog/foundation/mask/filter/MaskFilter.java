package com.github.stazxr.zblog.foundation.mask.filter;

import com.alibaba.fastjson2.filter.ValueFilter;
import com.github.stazxr.zblog.foundation.mask.MaskScene;
import com.github.stazxr.zblog.foundation.mask.MaskUtil;
import com.github.stazxr.zblog.foundation.mask.core.FieldMask;
import com.github.stazxr.zblog.util.collection.CollectionUtils;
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
        if (value instanceof String) {
            return MaskUtil.desensitized(String.valueOf(value), fieldMask.type());
        }
        if (value instanceof Collection) {
            List<Object> maskList = new ArrayList<>();
            ((Collection<?>) value).forEach(k -> {
                if (k instanceof String) {
                    maskList.add(MaskUtil.desensitized(String.valueOf(k), fieldMask.type()));
                } else {
                    maskList.add(doMaskValue(fieldMask, k));
                }
            });
            return maskList;
        }
        if (value instanceof Map) {
            Map<?, ?> newMap = (Map<?, ?>) value;
            Map<Object, Object> maskMap = new HashMap<>(CollectionUtils.mapSize(newMap.size()));
            newMap.forEach((k, v) -> {
                if (v instanceof String) {
                    maskMap.put(k, MaskUtil.desensitized((String) v, fieldMask.type()));
                } else {
                    maskMap.put(k, doMaskValue(fieldMask, v));
                }
            });
            return maskMap;
        }

        return value;
    }
}
