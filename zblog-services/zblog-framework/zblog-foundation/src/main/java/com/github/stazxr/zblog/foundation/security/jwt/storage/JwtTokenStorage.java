package com.github.stazxr.zblog.foundation.security.jwt.storage;

import java.util.Date;

/**
 * 该接口定义了存储和管理 JSON Web Token (JWT) 的操作
 *
 * @author SunTao
 * @since 2022-01-19
 */
public interface JwtTokenStorage {
    /**
     * 存储令牌。
     *
     * @param uid      用户的唯一标识符（通常是用户 ID）
     * @param token    令牌信息
     * @param duration 令牌的有效时间，单位为秒
     */
    void put(String uid, TokenPayload token, int duration);

    /**
     * 更新访问令牌
     *
     * @param uid      用户的唯一标识符（通常是用户 ID）
     * @param token    令牌信息
     */
    void update(String uid, TokenPayload token);

    /**
     * 条件更新访问令牌。只有当前会话、刷新令牌和原访问令牌均匹配，且会话未过期、未被踢出时才允许更新。
     * 不延长会话有效期。
     *
     * @param uid 用户ID
     * @param refreshTokenId 当前刷新令牌ID
     * @param expectedAccessTokenId 读取会话时的访问令牌ID
     * @param accessTokenId 新访问令牌ID
     * @param renewTime 续签时间
     * @param expirationTime 刷新令牌过期时间（提交时再次检查）
     * @return 是否成功提交续签
     */
    default boolean renewAccessToken(String uid, String refreshTokenId, String expectedAccessTokenId,
            String accessTokenId, Date renewTime, Date expirationTime) {
        throw new UnsupportedOperationException("当前令牌存储不支持条件续签");
    }

    /**
     * 获取令牌。
     *
     * @param uid 用户的唯一标识符（通常是用户 ID）
     * @return 令牌信息，若不存在则返回 null
     */
    TokenPayload get(String uid);

    /**
     * 移除令牌。
     *
     * @param uid 用户的唯一标识符（通常是用户 ID）
     */
    void remove(String uid);

    /**
     * 记录令牌访问时间。
     *
     * @param token 令牌信息
     * @param accessTime  访问时间
     */
    void updateAccessTime(TokenPayload token, Date accessTime);

    /**
     * 加载令牌访问时间
     *
     * @param token 令牌信息
     */
    void loadLastAccessTime(TokenPayload token);

    /**
     * 仅删除指定登录周期的会话，避免旧请求注销新登录。
     *
     * @param uid 用户的唯一标识符（通常是用户 ID）
     * @param sessionId 会话ID
     * @return 是否删除成功
     */
    boolean removeSession(String uid, String sessionId);
}
