package com.github.stazxr.zblog.foundation.security.cache;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 管理 {IP} 黑白名单的缓存类。
 * <p>
 * 提供线程安全的操作，用于检查 {IP} 是否存在于黑名单或白名单中，
 * 并支持对名单的批量更新。
 * </p>
 *
 * @author SunTao
 * @since 2024-11-17
 */
public class BlackWhiteListCache {
    /**
     * 白名单集合。
     */
    private static volatile Set<String> WHITE_LIST = Collections.emptySet();

    /**
     * 黑名单集合。
     */
    private static volatile Set<String> BLACK_LIST = Collections.emptySet();

    /**
     * 判断检查对象是否在白名单中。
     *
     * @param check 检查对象
     * @return 如果存在于白名单中返回 {@code true}，否则返回 {@code false}
     */
    public static boolean isWhitelisted(String check) {
        return check != null && WHITE_LIST.contains(check);
    }

    /**
     * 判断检查对象是否在黑名单中。
     *
     * @param check 检查对象
     * @return 如果存在于黑名单中返回 {@code true}，否则返回 {@code false}
     */
    public static boolean isBlacklisted(String check) {
        return check != null && BLACK_LIST.contains(check);
    }

    /**
     * 更新白名单，将白名单替换为指定的新集合。
     *
     * @param newWhitelist 包含新的白名单集合
     * 传入 {@code null} 时清空名单。
     */
    public void updateWhitelist(Set<String> newWhitelist) {
        WHITE_LIST = snapshot(newWhitelist);
    }

    /**
     * 更新黑名单，将黑名单替换为指定的新集合。
     *
     * @param newBlacklist 包含新的黑名单集合
     * 传入 {@code null} 时清空名单。
     */
    public void updateBlacklist(Set<String> newBlacklist) {
        BLACK_LIST = snapshot(newBlacklist);
    }

    /** 完整构造新名单后一次性发布，避免刷新时出现空名单窗口。 */
    private static Set<String> snapshot(Set<String> source) {
        if (source == null || source.isEmpty()) {
            return Collections.emptySet();
        }
        Set<String> copy = new HashSet<>(source);
        copy.remove(null);
        return Collections.unmodifiableSet(copy);
    }
}

