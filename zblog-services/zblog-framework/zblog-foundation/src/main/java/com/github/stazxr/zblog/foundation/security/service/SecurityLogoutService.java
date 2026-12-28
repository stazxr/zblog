package com.github.stazxr.zblog.foundation.security.service;

/**
 * 用于管理系统中的安全注销服务接口。
 *
 * @author SunTao
 * @since 2024-11-16
 */
public interface SecurityLogoutService {
    /**
     * 清理用户的登录信息。
     *
     * @param userId 用户标识
     */
    void clearUserLoginInfo(String userId);

    /**
     * 只清除本次认证所属的会话。
     *
     * @param userId    用户标识
     * @param sessionId 会话标识
     */
    default void clearUserLoginInfo(String userId, String sessionId) {
        clearUserLoginInfo(userId);
    }
}
