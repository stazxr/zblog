package com.github.stazxr.zblog.foundation.captcha.handler;

import com.github.stazxr.zblog.foundation.captcha.Captcha;
import com.github.stazxr.zblog.foundation.captcha.CaptchaException;
import com.github.stazxr.zblog.foundation.captcha.CaptchaVerifyResult;

/**
 * 用于处理验证码的接口。
 * <p>
 * 该接口定义了创建和校验验证码的方法。
 * </p>
 *
 * @author SunTao
 * @since 2024-08-21
 */
public interface CaptchaHandler {
    /**
     * 创建一个新的验证码。
     *
     * @param key 生成验证码所属内容的字符串标识（JSON、TYPE等）
     * @return 创建的验证码对象
     * @throws CaptchaException 验证码生成失败
     */
    Captcha createCaptcha(String key) throws CaptchaException;

    /**
     * 一次性校验验证码。无论输入是否匹配，已找到的验证码都会失效。
     *
     * @param captchaId 验证码唯一标识
     * @param text 用户输入的验证码
     * @return 校验结果
     */
    CaptchaVerifyResult verifyCaptcha(String captchaId, String text);
}
