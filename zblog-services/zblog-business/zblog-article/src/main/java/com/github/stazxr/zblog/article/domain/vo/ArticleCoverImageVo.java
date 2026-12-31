package com.github.stazxr.zblog.article.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 文章封面地址信息
 *
 * @author SunTao
 * @since 2026-10-18
 */
@ApiModel(value = "ArticleCoverImageVo", description = "文章封面地址信息")
public class ArticleCoverImageVo implements Serializable {
    private static final long serialVersionUID = 980901161806681135L;

    /**
     * 文章id
     */
    @ApiModelProperty(value = "文章id")
    private Long articleId;

    /**
     * 文章封面地址
     */
    @ApiModelProperty(value = "文章封面地址")
    private String coverImage;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }
}
