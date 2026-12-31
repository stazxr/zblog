package com.github.stazxr.zblog.column.domain.vo;

import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;

/**
 * 专栏详情
 */
@ApiModel("专栏VO")
public class ColumnVo extends BaseVo {
    private static final long serialVersionUID = -5857828430520686272L;

    /**
     * 专栏id
     */
    @ApiModelProperty("专栏id")
    private Long id;

    @ApiModelProperty("专栏版本号")
    private Integer version;

    /**
     * 专栏名称
     */
    @ApiModelProperty("专栏名称")
    private String name;

    /**
     * 路径标识
     */
    @ApiModelProperty("路径标识")
    private String slug;

    /**
     * 专栏描述
     */
    @ApiModelProperty("专栏描述")
    private String description;

    /**
     * 是否启用
     */
    @ApiModelProperty("是否启用")
    private Boolean enabled;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer sort;

    /**
     * 文章数
     */
    @ApiModelProperty("文章数")
    private Integer articleCount;

    /**
     * 专栏目录
     */
    @ApiModelProperty("专栏目录")
    private List<ArticleColumnVo> articleList;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Integer getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Integer articleCount) {
        this.articleCount = articleCount;
    }

    public List<ArticleColumnVo> getArticleList() {
        return articleList;
    }

    public void setArticleList(List<ArticleColumnVo> articleList) {
        this.articleList = articleList;
    }
}
