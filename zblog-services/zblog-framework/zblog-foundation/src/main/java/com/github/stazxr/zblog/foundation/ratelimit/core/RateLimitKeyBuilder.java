package com.github.stazxr.zblog.foundation.ratelimit.core;

import com.github.stazxr.zblog.util.net.IpUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 构建 Redis 限流 Key
 *
 * @author SunTao
 * @since 2025-02-08
 */
public class RateLimitKeyBuilder {
    /**
     * 根据规则生成多个维度 key
     */
    public static List<String> buildKeys(HttpServletRequest request, RateLimitRule rule, String userId) {
        List<String> keys = new ArrayList<>();
        String uri = request.getRequestURI().toLowerCase(Locale.ROOT);

        // 多维限流的键按接口共享 Redis Cluster 哈希槽。
        int dimensions = (rule.isEnableIp() ? 1 : 0) + (rule.isEnableUser() ? 1 : 0) + (rule.isEnableApi() ? 1 : 0);
        if (dimensions > 1) {
            uri = "{" + uri + "}";
        }

        // IP 维度
        if (rule.isEnableIp()) {
            keys.add("limit:ip:" + IpUtils.getTrustedIp(request) + ":" + uri);
        }

        // 用户维度
        if (rule.isEnableUser() && userId != null) {
            keys.add("limit:user:" + userId + ":" + uri);
        }

        // 接口维度
        if (rule.isEnableApi()) {
            keys.add("limit:api:" + uri);
        }

        return keys;
    }
}
