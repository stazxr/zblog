package com.github.stazxr.zblog.article.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 文章微信公众号同步配置信息
 *
 * @author SunTao
 * @since 2026-11-01
 */
@ApiModel("文章微信公众号同步配置DTO")
public class ArticleWechatSyncConfigDto implements Serializable {
    private static final long serialVersionUID = -875137277660093699L;

    /**
     * 文章id
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty(value = "文章id")
    private Long articleId;

    /**
     * 同步的文章版本
     */
    @NotNull(message = "{ARTICLE_WECHAT_ARTICLE_VERSION_REQUIRED}")
    @ApiModelProperty(value = "同步的文章版本")
    private Integer articleVersion;

    /**
     * 微信公众号封面id
     */
    @ApiModelProperty(value = "微信公众号封面id")
    private Long wechatCoverImageId;

    /**
     * 微信公众号文章标题
     */
    @NotBlank(message = "{ARTICLE_WECHAT_TITLE_REQUIRED}")
    @ApiModelProperty(value = "微信公众号文章标题")
    private String wechatTitle;

    /**
     * 微信公众号文章作者
     */
    @ApiModelProperty(value = "微信公众号文章作者")
    private String wechatAuthor;

    /**
     * 微信公众号文章摘要
     */
    @ApiModelProperty(value = "微信公众号文章摘要")
    private String wechatDigest;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Integer getArticleVersion() {
        return articleVersion;
    }

    public void setArticleVersion(Integer articleVersion) {
        this.articleVersion = articleVersion;
    }

    public Long getWechatCoverImageId() {
        return wechatCoverImageId;
    }

    public void setWechatCoverImageId(Long wechatCoverImageId) {
        this.wechatCoverImageId = wechatCoverImageId;
    }

    public String getWechatTitle() {
        return wechatTitle;
    }

    public void setWechatTitle(String wechatTitle) {
        this.wechatTitle = wechatTitle;
    }

    public String getWechatAuthor() {
        return wechatAuthor;
    }

    public void setWechatAuthor(String wechatAuthor) {
        this.wechatAuthor = wechatAuthor;
    }

    public String getWechatDigest() {
        return wechatDigest;
    }

    public void setWechatDigest(String wechatDigest) {
        this.wechatDigest = wechatDigest;
    }
}
