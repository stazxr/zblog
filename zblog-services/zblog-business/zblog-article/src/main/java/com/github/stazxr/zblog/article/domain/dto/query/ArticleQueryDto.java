package com.github.stazxr.zblog.article.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 文章查询
 *
 * @author SunTao
 * @since 2022-12-03
 */
@ApiModel("文章查询参数")
public class ArticleQueryDto extends PageParam {
    private static final long serialVersionUID = 6190775176041347791L;

    /**
     * 作者id
     */
    @ApiModelProperty("作者id")
    private Long authorId;

    /**
     * 状态查询
     */
    @ApiModelProperty("状态查询")
    private String tagStatus;

    /**
     * 仅显示可加入专栏的已发布版本
     */
    @ApiModelProperty("仅显示可加入专栏的已发布版本")
    private Boolean columnCandidate;

    /**
     * 文章标题
     */
    @ApiModelProperty("文章标题")
    private String title;

    /**
     * 路径标识
     */
    @ApiModelProperty("路径标识")
    private String slug;

    /**
     * 分类id
     */
    @ApiModelProperty("分类id")
    private Long categoryId;

    /**
     * 标签id
     */
    @ApiModelProperty("标签id")
    private Long tagId;

    /**
     * 文章类型
     */
    @ApiModelProperty("文章类型")
    private Integer articleType;

    /**
     * 文章状态
     */
    @ApiModelProperty("文章状态")
    private Integer articleStatus;

    /**
     * 文章权限
     */
    @ApiModelProperty("文章权限")
    private Integer articlePerm;

    /**
     * 评论状态
     */
    @ApiModelProperty("评论状态")
    private Boolean commentFlag;

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getTagStatus() {
        return tagStatus;
    }

    public void setTagStatus(String tagStatus) {
        this.tagStatus = tagStatus;
    }

    public Boolean getColumnCandidate() {
        return columnCandidate;
    }

    public void setColumnCandidate(Boolean columnCandidate) {
        this.columnCandidate = columnCandidate;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    public Integer getArticleType() {
        return articleType;
    }

    public void setArticleType(Integer articleType) {
        this.articleType = articleType;
    }

    public Integer getArticleStatus() {
        return articleStatus;
    }

    public void setArticleStatus(Integer articleStatus) {
        this.articleStatus = articleStatus;
    }

    public Integer getArticlePerm() {
        return articlePerm;
    }

    public void setArticlePerm(Integer articlePerm) {
        this.articlePerm = articlePerm;
    }

    public Boolean getCommentFlag() {
        return commentFlag;
    }

    public void setCommentFlag(Boolean commentFlag) {
        this.commentFlag = commentFlag;
    }
}
