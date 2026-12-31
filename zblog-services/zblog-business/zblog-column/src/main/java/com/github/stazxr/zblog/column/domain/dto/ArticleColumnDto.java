package com.github.stazxr.zblog.column.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 专栏选文
 */
@ApiModel("专栏选文")
public class ArticleColumnDto extends BaseDto {
    private static final long serialVersionUID = -2688120218318728596L;

    /**
     * 文章id
     */
    @ApiModelProperty("文章id")
    private Long articleId;

    /**
     * 专栏选文标题
     */
    @ApiModelProperty("专栏选文标题")
    private String articleTitle;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public String getArticleTitle() {
        return articleTitle;
    }

    public void setArticleTitle(String articleTitle) {
        this.articleTitle = articleTitle;
    }
}
