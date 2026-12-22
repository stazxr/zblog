package com.github.stazxr.zblog.foundation.captcha;

import com.github.stazxr.zblog.foundation.captcha.CaptchaType;

public class CaptchaTest {
    public static void main(String[] args) {
        CaptchaType captchaType = CaptchaType.of("Default");
        System.out.println(captchaType);
    }
}
