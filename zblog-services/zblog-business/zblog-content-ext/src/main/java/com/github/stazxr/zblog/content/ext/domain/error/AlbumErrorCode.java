package com.github.stazxr.zblog.content.ext.domain.error;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AlbumErrorCode implements ErrorCode {
    EALBUA001("ALBUM_CONFLICT"),
    EALBUA002("ALBUM_NAME_EXISTS"),
    EALBUA003("ALBUM_NOT_EMPTY"),
    EALBUA004("ALBUM_ACTION_INVALID"),
    EALBUA005("ALBUM_PHOTO_CHANGED");

    private final String i18nKey;

    @Override
    public String getCode() {
        return name();
    }
}
