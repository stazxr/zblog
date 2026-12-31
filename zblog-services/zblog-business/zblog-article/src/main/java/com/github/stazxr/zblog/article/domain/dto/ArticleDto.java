package com.github.stazxr.zblog.article.domain.dto;

import com.github.stazxr.zblog.file.api.model.UploadFileDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.List;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 文章信息
 *
 * @author SunTao
 * @since 2026-09-15
 */
@ApiModel(value = "文章DTO")
public class ArticleDto implements Serializable {
    private static final long serialVersionUID = 5062863709675309457L;

    /**
     * 文章id
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty(value = "文章id")
    private Long id;

    /**
     * 文章标题
     */
    @NotBlank(message = "{ARTICLE_TITLE_REQUIRED}")
    @ApiModelProperty(value = "文章标题")
    private String title;

    /**
     * 路径标识
     */
    @NotBlank(message = "{ARTICLE_SLUG_REQUIRED}")
    @ApiModelProperty(value = "路径标识")
    private String slug;

    /**
     * 文章摘要
     */
    @NotBlank(message = "{ARTICLE_SUMMARY_REQUIRED}")
    @ApiModelProperty(value = "文章摘要")
    private String summary;

    /**
     * 文章内容（Markdown）
     */
    @ApiModelProperty(value = "文章内容（Markdown）")
    private String contentMd;

    /**
     * 文章内容（Html）
     */
    @ApiModelProperty(value = "文章内容（Html）")
    private String contentHtml;

    /**
     * 封面类型
     */
    @NotNull(message = "{ARTICLE_COVER_IMAGE_TYPE_REQUIRED}")
    @ApiModelProperty(value = "封面类型")
    private Integer coverImageType;

    /**
     * 封面图片列表
     */
    @ApiModelProperty(value = "封面图片")
    private List<UploadFileDto> coverImages;

    /**
     * 分类ID
     */
    @NotNull(message = "{ARTICLE_CATEGORY_ID_REQUIRED}")
    @ApiModelProperty(value = "分类ID")
    private Long categoryId;

    /**
     * 文章标签列表
     */
    @ApiModelProperty(value = "文章标签列表")
    private List<String> tags;

    /**
     * 是否允许评论
     */
    @NotNull(message = "{ARTICLE_COMMENT_FLAG_REQUIRED}")
    @ApiModelProperty(value = "是否允许评论")
    private Boolean commentFlag;

    /**
     * 文章类型
     */
    @NotNull(message = "{ARTICLE_TYPE_REQUIRED}")
    @ApiModelProperty(value = "文章类型")
    private Integer articleType;

    /**
     * 文章来源名称
     */
    @ApiModelProperty(value = "文章来源名称")
    private String sourceName;

    /**
     * 原作者
     */
    @ApiModelProperty(value = "原作者")
    private String sourceAuthor;

    /**
     * 原文地址
     */
    @ApiModelProperty(value = "原文地址")
    private String sourceUrl;

    /**
     * 文章权限
     */
    @NotNull(message = "{ARTICLE_PERM_REQUIRED}")
    @ApiModelProperty(value = "文章权限")
    private Integer articlePerm;

    /**
     * SEO标题
     */
    @ApiModelProperty(value = "SEO标题")
    private String seoTitle;

    /**
     * SEO关键词
     */
    @ApiModelProperty(value = "SEO关键词")
    private String seoKeywords;

    /**
     * SEO描述
     */
    @ApiModelProperty(value = "SEO描述")
    private String seoDescription;

    /**
     * 发布时间
     */
    @ApiModelProperty(value = "发布时间")
    private String publishTime;

    /**
     * 文章编辑版本号
     */
    @NotNull(message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 1, message = "{LOCK_VERSION_INVALID}")
    @ApiModelProperty("文章编辑版本号")
    private Integer lockVersion;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getContentMd() {
        return contentMd;
    }

    public void setContentMd(String contentMd) {
        this.contentMd = contentMd;
    }

    public String getContentHtml() {
        return contentHtml;
    }

    public void setContentHtml(String contentHtml) {
        this.contentHtml = contentHtml;
    }

    public Integer getCoverImageType() {
        return coverImageType;
    }

    public void setCoverImageType(Integer coverImageType) {
        this.coverImageType = coverImageType;
    }

    public List<UploadFileDto> getCoverImages() {
        return coverImages;
    }

    public void setCoverImages(List<UploadFileDto> coverImages) {
        this.coverImages = coverImages;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
    }

    public Boolean getCommentFlag() {
        return commentFlag;
    }

    public void setCommentFlag(Boolean commentFlag) {
        this.commentFlag = commentFlag;
    }

    public Integer getArticleType() {
        return articleType;
    }

    public void setArticleType(Integer articleType) {
        this.articleType = articleType;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
    }

    public String getSourceAuthor() {
        return sourceAuthor;
    }

    public void setSourceAuthor(String sourceAuthor) {
        this.sourceAuthor = sourceAuthor;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public Integer getArticlePerm() {
        return articlePerm;
    }

    public void setArticlePerm(Integer articlePerm) {
        this.articlePerm = articlePerm;
    }

    public String getSeoTitle() {
        return seoTitle;
    }

    public void setSeoTitle(String seoTitle) {
        this.seoTitle = seoTitle;
    }

    public String getSeoKeywords() {
        return seoKeywords;
    }

    public void setSeoKeywords(String seoKeywords) {
        this.seoKeywords = seoKeywords;
    }

    public String getSeoDescription() {
        return seoDescription;
    }

    public void setSeoDescription(String seoDescription) {
        this.seoDescription = seoDescription;
    }

    public String getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(String publishTime) {
        this.publishTime = publishTime;
    }

    public Integer getLockVersion() {
        return lockVersion;
    }

    public void setLockVersion(Integer lockVersion) {
        this.lockVersion = lockVersion;
    }
}