package com.github.stazxr.zblog.file.error;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;

public enum ContentImageErrorCode implements ErrorCode {
    EIMGSA001("CONTENT_IMAGE_INVALID"),
    EIMGSA002("CONTENT_IMAGE_UNAVAILABLE");

    private final String i18nKey;

    ContentImageErrorCode(String i18nKey) {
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
