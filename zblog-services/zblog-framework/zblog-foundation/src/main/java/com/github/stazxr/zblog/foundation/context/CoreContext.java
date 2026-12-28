package com.github.stazxr.zblog.foundation.context;

import com.github.stazxr.zblog.foundation.context.entity.ContextTag;
import com.github.stazxr.zblog.foundation.context.autoconfigure.properties.ContextProperties;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 核心上下文管理类（CoreContext）。
 *
 * <p>
 * 每个 CoreContext 实例持有自己的上下文 Map 和只读标签集合，用于存储允许的上下文标签。
 * CoreContext 实例通常通过 {@link CoreContextHolder} 以线程本地 ThreadLocal 的方式管理，
 * 保证线程安全。
 * </p>
 *
 * @author SunTao
 * @since 2024-07-02
 */
public class CoreContext {
    /** 线程上下文标签 Map，存储 key-value 对 */
    private final Map<String, String> contextMap = new ConcurrentHashMap<>();

    /** 快照之间只共享只读的标签集合。 */
    private final Set<String> allowedTags;

    /** 从配置共享的只读请求头白名单。 */
    private final Set<String> allowedHeaders;

    /**
     * 构造函数
     *
     * @param contextProperties 上下文配置属性
     */
    public CoreContext(ContextProperties contextProperties) {
        this(contextProperties.getAllowedTags(), contextProperties.getAllowedHeaders());
    }

    private CoreContext(Set<String> allowedTags, Set<String> allowedHeaders) {
        this.allowedTags = allowedTags;
        this.allowedHeaders = allowedHeaders;
    }

    /**
     * 获取当前上下文可从请求头读取的标签。
     *
     * @return 只读的自定义请求头集合
     */
    Set<String> getAllowedHeaders() {
        return allowedHeaders;
    }

    /**
     * 获取指定 key 的上下文值。
     *
     * @param key 标签名称
     * @return 标签值，如果不存在返回 null
     */
    public String get(String key) {
        if (key == null) return null;
        return contextMap.get(key.toLowerCase(Locale.ROOT));
    }

    /**
     * 添加单个上下文标签。
     * <p>
     * 如果标签名不在允许列表中，则不会被存储。
     * 标签名在存储时会转换为小写，以保证大小写不敏感。
     * </p>
     *
     * @param contextTag 上下文标签
     */
    public void put(ContextTag contextTag) {
        if (contextTag == null || contextTag.getTagName() == null) return;

        String key = contextTag.getTagName().toLowerCase(Locale.ROOT);
        if (allowedTags.contains(key) && contextTag.getTagValue() != null) {
            contextMap.put(key, contextTag.getTagValue());
        }
    }

    /**
     * 批量添加上下文标签。
     *
     * @param tags 上下文标签列表
     */
    public void putAll(List<ContextTag> tags) {
        if (tags == null || tags.isEmpty()) return;
        tags.forEach(this::put);
    }

    /**
     * 复制上下文。
     */
    public CoreContext copy() {
        CoreContext copy = new CoreContext(allowedTags, allowedHeaders);
        copy.contextMap.putAll(contextMap);
        return copy;
    }

    /**
     * 获取当前上下文 Map 的不可修改副本。
     * <p>
     * 用于外部只读访问，如 {@link Context#getAll()} 调用。
     * </p>
     *
     * @return 上下文 Map 的只读副本
     */
    public Map<String, String> getContextMap() {
        return Collections.unmodifiableMap(new HashMap<>(contextMap));
    }

    /**
     * 获取上下文 Map 的字符串表示，方便调试。
     *
     * @return contextMap 的 toString
     */
    public String getContextMapAsString() {
        return contextMap.toString();
    }

    /**
     * 清空当前上下文的标签值。
     */
    public void clear() {
        contextMap.clear();
    }
}
