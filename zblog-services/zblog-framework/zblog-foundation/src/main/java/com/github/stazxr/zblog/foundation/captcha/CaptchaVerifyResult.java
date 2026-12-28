package com.github.stazxr.zblog.foundation.captcha;

/**
 * 图形验证码的一次性校验结果。
 *
 * @author SunTao
 * @since 2026-12-28
 */
public enum CaptchaVerifyResult {
    /**
     * 验证码匹配。
     */
    SUCCESS,

    /**
     * 验证码不存在、已过期或已使用。
     */
    EXPIRED,

    /**
     * 输入不匹配，本次验证码已失效。
     */
    INCORRECT
}
