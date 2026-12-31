package com.github.stazxr.zblog.article.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 文章标签名称信息
 *
 * @author SunTao
 * @since 2026-10-18
 */
@ApiModel(value = "ArticleTagNameVo", description = "文章标签名称信息")
public class ArticleTagNameVo implements Serializable {
    private static final long serialVersionUID = -8660429690435731865L;

    /**
     * 文章id
     */
    @ApiModelProperty(value = "文章id")
    private Long articleId;

    /**
     * 标签名称
     */
    @ApiModelProperty(value = "标签名称")
    private String tagName;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }
}
