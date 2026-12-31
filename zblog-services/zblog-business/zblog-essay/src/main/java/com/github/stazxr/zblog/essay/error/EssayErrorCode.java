package com.github.stazxr.zblog.essay.error;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;

public enum EssayErrorCode implements ErrorCode {
    EESSYA001("ESSAY_CONFLICT"),
    EESSYA002("ESSAY_EMPTY"),
    EESSYA003("ESSAY_IMAGE_DUPLICATE");

    private final String i18nKey;

    EssayErrorCode(String i18nKey) {
        this.i18nKey = i18nKey;
    }

    @Override
    public String getI18nKey() {
        return i18nKey;
    }

    @Override
    public String getCode() {
        return name();
    }
}
