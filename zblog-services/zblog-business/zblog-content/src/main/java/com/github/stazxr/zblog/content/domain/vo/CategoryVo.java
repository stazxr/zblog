package com.github.stazxr.zblog.content.domain.vo;

import com.github.stazxr.zblog.core.base.VersionedVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 分类VO
 *
 * @author SunTao
 * @since 2022-11-18
 */
@ApiModel("分类VO")
public class CategoryVo extends VersionedVo {
    private static final long serialVersionUID = 353567845249460600L;

    /**
     * 分类id
     */
    @ApiModelProperty("分类id")
    private Long id;

    /**
     * 父分类id
     */
    @ApiModelProperty("父分类id")
    private Long pid;

    /**
     * 父分类名称
     */
    @ApiModelProperty("父分类名称")
    private String parentName;

    /**
     * 分类名称
     */
    @ApiModelProperty("分类名称")
    private String name;

    /**
     * 路径标识
     */
    @ApiModelProperty("路径标识")
    private String slug;

    /**
     * 分类封面图
     */
    @ApiModelProperty("分类封面图")
    private String imageUrl;

    /**
     * 分类描述
     */
    @ApiModelProperty("分类描述")
    private String description;

    /**
     * SEO标题
     */
    @ApiModelProperty("SEO标题")
    private String seoTitle;

    /**
     * SEO关键词
     */
    @ApiModelProperty("SEO关键词")
    private String seoKeywords;

    /**
     * SEO描述
     */
    @ApiModelProperty("SEO描述")
    private String seoDescription;

    /**
     * SEO收录状态
     */
    @ApiModelProperty("SEO收录状态")
    private Boolean seoSearch;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer sort;

    /**
     * 是否启用
     */
    @ApiModelProperty("是否启用")
    private Boolean enabled;

    /**
     * 是否前台展示
     */
    @ApiModelProperty("是否前台展示")
    private Boolean visible;

    /**
     * 文章数
     */
    @ApiModelProperty("文章数")
    private Integer articleCount;

    /**
     * 子分类列表
     */
    @ApiModelProperty("子分类列表")
    private List<CategoryVo> children;

    /**
     * 子分类数
     */
    @ApiModelProperty("子分类数")
    private int subCount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public Boolean getSeoSearch() {
        return seoSearch;
    }

    public void setSeoSearch(Boolean seoSearch) {
        this.seoSearch = seoSearch;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Boolean getVisible() {
        return visible;
    }

    public void setVisible(Boolean visible) {
        this.visible = visible;
    }

    public Integer getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Integer articleCount) {
        this.articleCount = articleCount;
    }

    public List<CategoryVo> getChildren() {
        return children;
    }

    public void setChildren(List<CategoryVo> children) {
        this.children = children;
    }

    public int getSubCount() {
        return subCount;
    }

    public void setSubCount(int subCount) {
        this.subCount = subCount;
    }

    public Boolean getHasChildren() {
        return subCount > 0;
    }
}
