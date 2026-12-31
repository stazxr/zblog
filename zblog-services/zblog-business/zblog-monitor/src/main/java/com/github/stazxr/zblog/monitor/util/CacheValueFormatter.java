package com.github.stazxr.zblog.monitor.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.filter.Filter;
import com.alibaba.fastjson2.filter.PropertyFilter;
import com.github.stazxr.zblog.foundation.mask.core.FieldMask;
import com.github.stazxr.zblog.foundation.mask.filter.ResponseMaskFilter;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 缓存详情展示工具
 *
 * @author SunTao
 * @since 2026-12-24
 */
public final class CacheValueFormatter {
    /**
     * 单条详情允许展示的最大 JSON 字符数。
     */
    private static final int MAX_LENGTH = 65536;

    /**
     * 兼顾未标注脱敏注解的令牌字段及 Map 键名。
     */
    private static final Pattern SENSITIVE = Pattern.compile(
            "password|passwd|secret|token|credential|authorization|cookie|apiKey|privateKey", Pattern.CASE_INSENSITIVE);

    /**
     * 运维查看缓存时始终执行字段脱敏。
     */
    private static final ResponseMaskFilter MASK = new ResponseMaskFilter() {
        /**
         * @param mask 字段脱敏配置
         * @return 始终脱敏，避免管理员权限绕过缓存展示限制
         */
        @Override
        protected boolean shouldMask(FieldMask mask) {
            return true;
        }
    };

    private CacheValueFormatter() {
    }

    /**
     * 提取运行时类型并生成脱敏后的 JSON 数据，超长内容仅返回提示。
     *
     * @param value 从缓存读取的值
     * @return 数据类型与可展示内容，或缓存状态说明
     */
    public static Map<String, Object> format(Object value) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (value == null) {
            result.put("status", "缓存不存在或已过期");
            return result;
        }
        result.put("dataType", value.getClass().getSimpleName());
        PropertyFilter visible = (object, name, fieldValue) -> MASK.includeField(object, name, fieldValue)
                && !SENSITIVE.matcher(name.replace("_", "").replace("-", "")).find();
        String json = JSON.toJSONString(value, new Filter[]{visible, MASK},
                JSONWriter.Feature.ReferenceDetection, JSONWriter.Feature.WriteLongAsString);
        if (json.length() > MAX_LENGTH) {
            result.put("status", "缓存内容超过 65536 个字符，已省略");
        } else {
            result.put("value", JSON.parse(json));
        }
        return result;
    }
}
