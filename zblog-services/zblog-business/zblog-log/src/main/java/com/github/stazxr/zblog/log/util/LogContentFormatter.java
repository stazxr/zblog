package com.github.stazxr.zblog.log.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.filter.Filter;
import com.alibaba.fastjson2.filter.PropertyFilter;
import com.github.stazxr.zblog.foundation.mask.filter.MaskFilter;
import com.github.stazxr.zblog.foundation.mask.filter.ResponseMaskFilter;
import java.util.regex.Pattern;

/** 请求和响应统一脱敏，超长结构整体省略，避免截断 JSON。 */
public final class LogContentFormatter {
    private static final Pattern SECRET = Pattern.compile("password|passwd|secret|token|authorization|cookie|api[_-]?key|credential|captcha", Pattern.CASE_INSENSITIVE);
    private static final ResponseMaskFilter IGNORE = new ResponseMaskFilter();

    private LogContentFormatter() {
    }

    /**
     * @param data 待记录的数据
     * @param limit 最大字符数
     * @return 安全快照，序列化失败时不回退到原始字符串
     */
    public static String snapshot(Object data, int limit) {
        try {
            PropertyFilter filter = (obj, name, value) -> !SECRET.matcher(name).find() && IGNORE.includeField(obj, name, value);
            String json = JSON.toJSONString(data, new Filter[]{filter, new MaskFilter()}, JSONWriter.Feature.ReferenceDetection);
            return json.length() <= Math.min(limit, 16383) ? json : "{\"omitted\":true}";
        } catch (RuntimeException ex) {
            return "{\"unavailable\":true}";
        }
    }

    /**
     * @param text 消息或堆栈
     * @param limit 字符上限
     * @return 限长后的安全文本
     */
    public static String text(String text, int limit) {
        if (text == null) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        for (String line : text.split("\\r?\\n")) {
            if (result.length() >= limit) {
                break;
            }
            if (result.length() > 0) {
                result.append('\n');
            }
            if (SECRET.matcher(line).find() && !line.matches("\\s*at [\\w.$/]+\\([\\w. :$-]+\\)")) {
                int split = line.indexOf(':');
                line = split > 0 && line.substring(0, split).matches("[A-Za-z0-9_.$]+(Exception|Error)")
                        ? line.substring(0, split) + ": [敏感信息已隐藏]" : "[敏感信息已隐藏]";
            }
            result.append(line, 0, Math.min(line.length(), limit - result.length()));
        }
        return result.toString();
    }
}
