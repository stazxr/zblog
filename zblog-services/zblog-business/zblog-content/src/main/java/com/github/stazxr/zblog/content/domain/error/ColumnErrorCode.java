package com.github.stazxr.zblog.content.domain.error;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;

/**
 * 专栏错误码定义。
 *
 * @author SunTao
 * @since 2026-12-18
 */
public enum ColumnErrorCode implements ErrorCode {
    /** 名称重复 */
    ECOLUA000("COLUMN_NAME_EXISTS"),
    /** 路径标识重复 */
    ECOLUA001("COLUMN_SLUG_EXISTS"),
    /** 启用时目录为空 */
    ECOLUA002("COLUMN_ARTICLE_REQUIRED"),
    /** 文章已失效 */
    ECOLUA003("COLUMN_ARTICLE_INVALID"),
    /** 选文标题未填写 */
    ECOLUA004("COLUMN_ARTICLE_TITLE_REQUIRED"),
    /** 重复选文 */
    ECOLUA005("COLUMN_ARTICLE_DUPLICATE"),
    /** 选文标题重复 */
    ECOLUA006("COLUMN_ARTICLE_TITLE_DUPLICATE"),
    /** 专栏版本冲突 */
    ECOLUA007("COLUMN_VERSION_CONFLICT");

    private final String i18nKey;

    ColumnErrorCode(String i18nKey) {
        this.i18nKey = i18nKey;
    }

    /**
     * 错误码，唯一且符合规范
     *
     * @return 错误码字符串
     */
    @Override
    public String getCode() {
        return name();
    }

    /**
     * 国际化 key，用于获取对应消息
     *
     * @return i18n key
     */
    @Override
    public String getI18nKey() {
        return i18nKey;
    }
}
