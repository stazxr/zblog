package com.github.stazxr.zblog.monitor.domain.enums;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 管理端允许查询的缓存分类及操作范围。
 * 未登记的键归入其他缓存，默认禁止读取内容和删除。
 *
 * @author SunTao
 * @since 2026-12-24
 */
public enum CacheCategory {
    USER("USER:", "用户信息", true, true, ""),
    TOKEN("TOKEN:", "登录会话", true, false, "请在在线会话中踢出用户"),
    TOKEN_ACCESS_TIME("TOKEN_ACCESS_TIME:", "会话访问时间", true, false, "请在在线会话中踢出用户"),
    CAPTCHA("CAPTCHA:", "图片验证码", false, true, ""),
    EMAIL_CODE("EMAIL_CODE:", "邮箱验证码", false, true, ""),
    RESOURCE("RESOURCE:", "资源", true, true, ""),
    RESOURCE_ROLES("RESOURCE_ROLES:", "资源权限", true, true, ""),
    OTHER("*", "其他缓存", false, false, "未登记的缓存仅允许查看元数据");

    private static final Map<String, CacheCategory> CATEGORY_MAP = new LinkedHashMap<>();

    private static final Map<String, String> LABEL_MAP;

    static {
        Map<String, String> labels = new LinkedHashMap<>();
        for (CacheCategory category : values()) {
            CATEGORY_MAP.put(category.prefix, category);
            labels.put(category.prefix, category.label);
        }
        LABEL_MAP = Collections.unmodifiableMap(labels);
    }

    /**
     * 分类标识，普通分类使用含冒号的前缀，其他缓存使用 *
     */
    private final String prefix;

    /**
     * 管理端展示的分类名称
     */
    private final String label;

    /**
     * 是否允许查看经过筛选的缓存内容
     */
    private final boolean readable;

    /**
     * 是否允许从缓存管理页面直接删除
     */
    private final boolean removable;

    /**
     * 禁止删除时的操作提示
     */
    private final String reason;

    /**
     * 定义分类及其操作限制。
     *
     * @param prefix    分类标识，普通分类使用含冒号的前缀，其他缓存使用 *
     * @param label     管理端展示的分类名称
     * @param readable  是否允许查看经过筛选的缓存内容
     * @param removable 是否允许从缓存管理页面直接删除
     * @param reason    禁止删除时的操作提示
     */
    CacheCategory(String prefix, String label, boolean readable, boolean removable, String reason) {
        this.prefix = prefix;
        this.label = label;
        this.readable = readable;
        this.removable = removable;
        this.reason = reason;
    }

    /**
     * 按枚举声明顺序提供筛选项，供列表和概览共用。
     *
     * @return 缓存键前缀与分类名称的只读映射
     */
    public static Map<String, String> getLabels() {
        return LABEL_MAP;
    }

    /**
     * 按第一个冒号识别分类，保留业务键中后续的版本号等分段。
     *
     * @param key 完整缓存键，例如 RESOURCE:v5:xxx
     * @return 匹配的分类，未登记或格式无效时返回 OTHER
     */
    public static CacheCategory fromKey(String key) {
        if (key == null || key.length() > 256) {
            return OTHER;
        }
        int index = key.indexOf(':');
        if (index <= 0 || index == key.length() - 1) {
            return OTHER;
        }
        return CATEGORY_MAP.getOrDefault(key.substring(0, index + 1), OTHER);
    }

    /**
     * @return 分类标识，普通分类使用含冒号的前缀，其他缓存使用 *
     */
    public String getPrefix() {
        return prefix;
    }

    /**
     * @return 管理端展示的分类名称
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return 是否允许查看经过筛选的缓存内容
     */
    public boolean isReadable() {
        return readable;
    }

    /**
     * @return 是否允许从缓存管理页面直接删除
     */
    public boolean isRemovable() {
        return removable;
    }

    /**
     * @return 禁止删除时的操作提示
     */
    public String getReason() {
        return reason;
    }
}
