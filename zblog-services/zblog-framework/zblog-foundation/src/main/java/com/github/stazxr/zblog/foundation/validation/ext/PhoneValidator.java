package com.github.stazxr.zblog.foundation.validation.ext;

import com.github.stazxr.zblog.foundation.validation.ext.annotation.Phone;

import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;

/**
 * 手机号校验规则
 *
 * @author SunTao
 * @since 2025-08-01
 */
public class PhoneValidator implements ConstraintValidator<Phone, String> {
    /**
     * 手机号正则
     */
    private static final String PHONE_REGEX = "^1[3-9]\\d{9}$";

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isEmpty()) {
            // 必填字段由 @NotBlank 约束。
            return true;
        }
        return value.matches(PHONE_REGEX);
    }
}