package com.github.stazxr.zblog.foundation.rest;

/**
 * 响应类型
 *
 * 额外扩展：com.github.stazxr.zblog.bas.security.core.TokenErrorType
 *
 * @author SunTao
 * @since 2026-06-01
 */
public interface ResultType {
    /**
     * 成功
     */
    String SUCCESS = "ST000000";

    /**
     * 登录失败
     */
    String LOGIN_FAILED = "ST000001";

    /**
     * 验签失败（不可续签）
     */
    String JWT_FAILED_WITHOUT_REFRESH = "ST000002";

    /**
     * 验签失败（尝试续签）
     */
    String JWT_FAILED_WITH_REFRESH = "ST000003";

    /**
     * 参数验证失败
     */
    String PARAM_FAILED = "ST000004";
}
