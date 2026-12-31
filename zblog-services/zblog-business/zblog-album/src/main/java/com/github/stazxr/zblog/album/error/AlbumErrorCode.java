package com.github.stazxr.zblog.album.error;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;

public enum AlbumErrorCode implements ErrorCode {
    EALBUA001("ALBUM_CONFLICT"),
    EALBUA002("ALBUM_NAME_EXISTS"),
    EALBUA003("ALBUM_NOT_EMPTY"),
    EALBUA004("ALBUM_ACTION_INVALID"),
    EALBUA005("ALBUM_PHOTO_CHANGED");

    private final String i18nKey;

    AlbumErrorCode(String i18nKey) {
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
