package com.github.stazxr.zblog.foundation.security.service.impl;

import com.github.stazxr.zblog.foundation.context.util.SpringContextHolder;
import com.github.stazxr.zblog.foundation.security.cache.SecurityUserCache;
import com.github.stazxr.zblog.foundation.security.jwt.storage.JwtTokenStorage;
import com.github.stazxr.zblog.foundation.security.service.SecurityLogoutService;

/**
 * 用于管理系统中的安全注销服务接口的默认实现。
 *
 * 支持在清理操作前后插入自定义逻辑，通过继承该类并重写 `beforeClear` 和 `afterClean` 方法实现。
 *
 * @author SunTao
 * @since 2024-11-16
 */
public class SecurityLogoutServiceImpl implements SecurityLogoutService {
    /**
     * JWT Token 存储服务
     */
    private volatile JwtTokenStorage jwtTokenStorage;

    /**
     * 清理用户的登录信息。
     *
     * @param userId 用户标识
     */
    public void clearUserLoginInfo(String userId) {
        clearUserLoginInfo(userId, null);
    }

    /**
     * 只清除本次认证所属的会话。
     *
     * @param userId    用户标识
     * @param sessionId 会话标识
     */
    @Override
    public void clearUserLoginInfo(String userId, String sessionId) {
        initBeans();

        // 在清理操作之前执行自定义逻辑
        beforeClear(userId);

        boolean success = false;
        try {
            // 更新 JWT Token 状态为已过期
            if (sessionId == null) {
                jwtTokenStorage.remove(userId);
            } else if (!jwtTokenStorage.removeSession(userId, sessionId)) {
                return;
            }

            // 清理用户的缓存信息
            SecurityUserCache.remove(userId);
            success = true;
        } catch (Exception e) {
            throw new RuntimeException("清理用户登录信息失败: " + userId, e);
        } finally {
            // 在清理操作之后执行自定义逻辑
            afterClean(userId, success);
        }
    }

    /**
     * 在清理用户登录信息之前执行的操作。
     *
     * @param userId 用户唯一标识符
     */
    protected void beforeClear(String userId) {
        // 默认实现为空，子类可重写
    }

    /**
     * 在清理用户登录信息之后执行的操作。
     *
     * @param userId 用户唯一标识符
     * @param success 执行结果
     */
    protected void afterClean(String userId, boolean success) {
        // 默认实现为空，子类可重写
    }

    /**
     * 初始化所需的 Bean，确保服务已加载。
     * <p>
     * 如果必须的 Bean 未能加载，将抛出 {@link RuntimeException}。
     * </p>
     */
    private void initBeans() {
        if (jwtTokenStorage == null) {
            synchronized (SecurityLogoutServiceImpl.class) {
                if (jwtTokenStorage == null) {
                    jwtTokenStorage = SpringContextHolder.getBean(JwtTokenStorage.class);
                    if (jwtTokenStorage == null) {
                        throw new RuntimeException("未找到 JwtTokenStorage 实例");
                    }
                }
            }
        }
    }
}
