package com.github.stazxr.zblog.column.domain.vo;

import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 专栏文章
 */
@ApiModel("专栏文章VO")
public class ArticleColumnVo extends BaseVo {
    private static final long serialVersionUID = 6414671507822359087L;

    /**
     * 文章id
     */
    @ApiModelProperty("文章id")
    private Long articleId;

    /**
     * 专栏文章标题
     */
    @ApiModelProperty("专栏文章标题")
    private String articleTitle;

    /**
     * 已发布文章标题
     */
    @ApiModelProperty("已发布文章标题")
    private String originalTitle;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer sort;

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

    public String getOriginalTitle() {
        return originalTitle;
    }

    public void setOriginalTitle(String originalTitle) {
        this.originalTitle = originalTitle;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }
}
