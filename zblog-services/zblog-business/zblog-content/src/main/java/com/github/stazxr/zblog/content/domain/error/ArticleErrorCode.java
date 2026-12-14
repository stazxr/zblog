package com.github.stazxr.zblog.content.domain.error;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;

/**
 * 文章错误码定义。
 *
 * @author SunTao
 * @since 2026-04-08
 */
public enum ArticleErrorCode implements ErrorCode {
    /** 文章状态标签不能为空 */
    EARTIA001("ARTICLE_QUERY_TAG_STATUS_EMPTY"),
    /** 封面自动生成失败，请选择其他封面类型 */
    EARTIA002("ARTICLE_TITLE_GENERATE_ERROR"),
    /** 请上传文章封面 */
    EARTIA003("ARTICLE_COVER_IMAGE_REQUIRED"),
    /** 请填写原文地址 */
    EARTIA004("ARTICLE_SOURCE_URL_REQUIRED"),
    /** 文章封面超出最大上传数 */
    EARTIA008("ARTICLE_COVER_IMAGE_OVER_MAX"),
    /** 文章状态异常 */
    EARTIA009("ARTICLE_X_STATUS_INVALID"),
    /** 文章 SLUG 不允许变更 */
    EARTIA010("ARTICLE_SLUG_FORBIDDEN_EDIT"),
    /** 文章自动发布时间不允许为空 */
    EARTIA011("ARTICLE_PUBLISH_TIME_REQUIRED"),
    /** 文章发布时间格式不正确 */
    EARTIA012("ARTICLE_PUBLISH_TIME_INVALID"),
    /** 私密文章不允许自动发布 */
    EARTIA013("ARTICLE_AUTO_PUBLISH_WITH_SELF"),
    /** 只有已发布的文章才能同步到微信公众号 */
    EARTIA014("ARTICLE_PUBLISH_WECHAT_STATUS_ERROR"),
    /** 请先前往个人用户中心配置微信公众号信息 */
    EARTIA015("ARTICLE_PUBLISH_WECHAT_NOT_CONFIG"),
    /** 发布微信公众号失败 */
    EARTIA016("ARTICLE_PUBLISH_WECHAT_FAILED"),
    /** 文章内容上传失败 */
    EARTIA017("ARTICLE_CONTENT_UPLOAD_FAILED"),
    /** 请上传微信公众号文章封面 */
    EARTIA018("ARTICLE_WECHAT_COVER_IMAGE_REQUIRED"),
    /** 微信公众号文章封面上传失败，请重试 */
    EARTIA019("ARTICLE_WECHAT_COVER_IMAGE_NOT_EXISTS"),
    /** 上传文章封面素材失败，请稍后重试 */
    EARTIA020("ARTICLE_UPLOAD_WECHAT_COVER_IMAGE_FAILED"),
    /** 不支持的文件格式 */
    EARTIA021("ARTICLE_CONTENT_UPLOAD_TYPE_NOT_SUPPORT"),
    /** 文章草稿初始化失败 */
    SARTIA001("ARTICLE_INIT_DRAFT_FAILED");

    private final String i18nKey;

    ArticleErrorCode(String i18nKey) {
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
