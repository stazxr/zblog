package com.github.stazxr.zblog.content.ext.domain.error;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ContentImageErrorCode implements ErrorCode {
    EIMGSA001("CONTENT_IMAGE_INVALID"),
    EIMGSA002("CONTENT_IMAGE_UNAVAILABLE");

    private final String i18nKey;

    @Override
    public String getCode() {
        return name();
    }
}
