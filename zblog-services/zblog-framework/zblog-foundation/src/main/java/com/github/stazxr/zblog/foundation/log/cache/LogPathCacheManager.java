package com.github.stazxr.zblog.foundation.log.cache;

import com.github.stazxr.zblog.foundation.log.autoconfigure.properties.LogControlProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * 日志路径缓存管理器.
 *
 * @author SunTao
 * @since 2024-05-19
 */
@Component
public class LogPathCacheManager {
    private static final Logger log = LoggerFactory.getLogger(LogPathCacheManager.class);

    private final LogPathCache cache = new LogPathCache();
    private final LogControlProperties logControlProperties;

    /** 每个应用上下文独立维护路径匹配结果。 */
    public LogPathCacheManager(LogControlProperties logControlProperties) {
        this.logControlProperties = logControlProperties;
    }

    /**
     * 判断某路径是否打印日志
     */
    public boolean enabledLog(String path) {
        try {
            if (!logControlProperties.isEnabled()) {
                // 未开启请求响应日志打印
                return false;
            }

            return cache.allowedLogWithCache(path, logControlProperties.getModel(), logControlProperties.getPaths());
        } catch (Exception e) {
            log.error("日志路径判断异常", e);
            return false;
        }
    }
}
