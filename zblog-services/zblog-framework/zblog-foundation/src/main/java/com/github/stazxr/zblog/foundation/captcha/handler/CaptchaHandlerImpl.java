package com.github.stazxr.zblog.foundation.captcha.handler;

import com.github.stazxr.zblog.foundation.captcha.Captcha;
import com.github.stazxr.zblog.foundation.captcha.CaptchaCache;
import com.github.stazxr.zblog.foundation.captcha.CaptchaException;
import com.github.stazxr.zblog.foundation.captcha.CaptchaVerifyResult;
import com.github.stazxr.zblog.foundation.captcha.factory.CaptchaFactory;

/**
 * {@link CaptchaHandler} 接口的实现类。
 *
 * @author SunTao
 * @since 2024-08-21
 */
public class CaptchaHandlerImpl implements CaptchaHandler {
    private final CaptchaFactory captchaFactory;

    public CaptchaHandlerImpl(CaptchaFactory captchaFactory) {
        this.captchaFactory = captchaFactory;
    }

    /**
     * 创建一个新的验证码。
     *
     * @param key 生成验证码所属内容的字符串标识（例如 JSON、TYPE 等）
     * @return 创建的 {@link Captcha} 对象
     * @throws CaptchaException 验证码生成失败
     */
    @Override
    public Captcha createCaptcha(String key) throws CaptchaException {
        return captchaFactory.createCaptcha(key);
    }

    /**
     * 一次性校验验证码。无论输入是否匹配，已找到的验证码都会失效。
     *
     * @param captchaId 验证码唯一标识
     * @param text 用户输入的验证码
     * @return 校验结果
     */
    @Override
    public CaptchaVerifyResult verifyCaptcha(String captchaId, String text) {
        return CaptchaCache.consumeAndVerify(captchaId, text);
    }
}
