package com.github.stazxr.zblog.foundation.captcha;

import com.github.stazxr.zblog.foundation.cache.util.GlobalCache;

import java.util.concurrent.TimeUnit;

/**
 * 验证码缓存类。
 *
 * @author SunTao
 * @since 2024-08-21
 */
public class CaptchaCache {
    public static final String CAPTCHA_CACHE_KEY = "CAPTCHA:";

    /**
     * 将验证码及其过期时间放入缓存中。
     *
     * @param captchaId  验证码的唯一标识符
     * @param text       验证码的内容
     * @param expireTime 验证码的过期时间（秒）
     */
    public static void put(String captchaId, String text, int expireTime) {
        GlobalCache.put(cacheKey(captchaId), text, expireTime, TimeUnit.SECONDS);
    }

    /**
     * 从缓存中移除指定的验证码。
     *
     * @param captchaId 验证码的唯一标识符
     */
    public static void remove(String captchaId) {
        GlobalCache.remove(cacheKey(captchaId));
    }

    /**
     * 原子取出并删除验证码，仅返回比对结果，避免向调用方暴露缓存明文。
     *
     * @param captchaId 验证码的唯一标识符
     * @param text      验证码
     * @return CaptchaVerifyResult 比对结果
     */
    public static CaptchaVerifyResult consumeAndVerify(String captchaId, String text) {
        if (captchaId == null || captchaId.isEmpty()) {
            return CaptchaVerifyResult.EXPIRED;
        }

        String expected = GlobalCache.getAndRemove(cacheKey(captchaId));
        if (expected == null) {
            return CaptchaVerifyResult.EXPIRED;
        }

        return expected.equals(text) ? CaptchaVerifyResult.SUCCESS : CaptchaVerifyResult.INCORRECT;
    }

    private static String cacheKey(String captchaId) {
        return CAPTCHA_CACHE_KEY.concat(captchaId);
    }
}
