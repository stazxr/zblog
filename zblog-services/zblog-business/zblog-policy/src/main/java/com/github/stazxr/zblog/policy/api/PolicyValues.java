package com.github.stazxr.zblog.policy.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.stazxr.zblog.policy.domain.dto.PolicySaveDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.foundation.validation.AssertException;
import java.io.IOException;
import java.util.Arrays;

public final class PolicyValues {
    private static final ObjectMapper JSON = new ObjectMapper();

    private PolicyValues() {}

    public static ObjectNode object() { return JSON.createObjectNode(); }

    /** 由 Jackson 构建完整的节点树，避免其他 JSON 转换器直接实例化 ObjectNode */
    public static ObjectNode toObjectNode(PolicySaveDto data) {
        return JSON.valueToTree(data);
    }

    public static ObjectNode parse(String text) {
        try { return (ObjectNode) JSON.readTree(text); }
        catch (IOException e) { throw new IllegalStateException("配置格式错误",e); }
    }


    public static void require(boolean condition, String message) {
        if (!condition) throw new AssertException(message);
    }

    public static String text(JsonNode data, String key, int max, boolean required) {
        JsonNode node = data.path(key);
        require(node.isTextual() || (!required && (node.isMissingNode() || node.isNull())), key + " 格式错误");
        String s = node.asText("").trim();
        require(s.length() <= max && (!required || !s.isEmpty()), key + " 为空或超长");
        return s;
    }

    public static int number(JsonNode data, String key, int min, int max) {
        JsonNode n = data.path(key);
        require(n.isIntegralNumber() && n.canConvertToInt() && n.intValue() >= min && n.intValue() <= max, key + " 超出范围");
        return n.intValue();
    }

    public static boolean bool(JsonNode data, String key) {
        require(data.path(key).isBoolean(), key + " 必须是布尔值");
        return data.get(key).booleanValue();
    }

    public static String choice(JsonNode data, String key, String... choices) {
        String value = data.path(key).asText();
        require(Arrays.asList(choices).contains(value), key + " 选项无效");
        return value;
    }

    public static String image(JsonNode data, String key) {
        String value = text(data,key,1000,false);
        require(value.isEmpty() || value.matches("(?i)(https?://[^/\\s]+.*|/(?!/).*|[a-z0-9_.-]+/.*|[a-z0-9_-]+\\.[a-z0-9]+)") && !value.contains("\\\\"), "图片地址无效");
        return value;
    }
}
