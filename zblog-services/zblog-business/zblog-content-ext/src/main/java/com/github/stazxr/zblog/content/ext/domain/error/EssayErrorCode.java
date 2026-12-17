package com.github.stazxr.zblog.content.ext.domain.error;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum EssayErrorCode implements ErrorCode {
    EESSYA001("ESSAY_CONFLICT"),
    EESSYA002("ESSAY_EMPTY"),
    EESSYA003("ESSAY_IMAGE_DUPLICATE");

    private final String i18nKey;

    @Override
    public String getCode() {
        return name();
    }
}
