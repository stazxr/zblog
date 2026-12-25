package com.github.stazxr.zblog.foundation.log.cache;

import org.springframework.util.AntPathMatcher;

import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * 日志路径缓存工具类.
 *
 * @author SunTao
 * @since 2024-05-19
 */
public class LogPathCache {

    private static final int MAX_CACHE_SIZE = 1024;
    private final AntPathMatcher matcher = new AntPathMatcher();
    private final Map<String, Boolean> decisions = new LinkedHashMap<String, Boolean>(128, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Boolean> eldest) {
            return size() > MAX_CACHE_SIZE;
        }
    };
    private int model = -1;
    private List<String> patterns = java.util.Collections.emptyList();

    /** 按当前模式和规则匹配。配置改变时丢弃旧结论，动态路径只淘汰最久未使用项。 */
    public synchronized boolean allowedLogWithCache(String path, int currentModel, List<String> paths) {
        if (currentModel != 0 && currentModel != 1) {
            return false;
        }
        if (model != currentModel || !patterns.equals(paths)) {
            patterns = new java.util.ArrayList<>(paths);
            model = currentModel;
            decisions.clear();
        }
        if (patterns.isEmpty()) {
            return model == 1;
        }
        Boolean cached = decisions.get(path);
        if (cached != null) {
            return cached;
        }
        boolean matched = patterns.stream().anyMatch(pattern -> matcher.match(pattern, path));
        boolean allowed = model == 0 ? matched : !matched;
        decisions.put(path, allowed);
        return allowed;
    }
}
