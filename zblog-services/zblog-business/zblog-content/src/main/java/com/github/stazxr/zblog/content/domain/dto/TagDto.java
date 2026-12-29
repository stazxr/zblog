package com.github.stazxr.zblog.content.domain.dto;

import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.core.base.VersionedDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 标签DTO
 *
 * @author SunTao
 * @since 2022-11-24
 */
@ApiModel("标签DTO")
public class TagDto extends VersionedDto {
    private static final long serialVersionUID = -3328999358062127622L;

    /**
     * 标签id
     */
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("标签id")
    private Long id;

    /**
     * 标签名称
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{TAG_NAME_REQUIRED}")
    @ApiModelProperty("标签名称")
    private String name;

    /**
     * 路径标识
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{TAG_SLUG_REQUIRED}")
    @ApiModelProperty("路径标识")
    private String slug;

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
    @NotNull(groups = {Create.class, Update.class}, message = "{TAG_SEARCH_INDEX_REQUIRED}")
    @ApiModelProperty("SEO收录状态")
    private Boolean seoSearch;

    /**
     * 是否启用
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{TAG_STATUS_REQUIRED}")
    @ApiModelProperty("是否启用")
    private Boolean enabled;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
