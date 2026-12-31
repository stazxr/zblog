package com.github.stazxr.zblog.tag.domain.dto;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 标签查询参数
 *
 * @author SunTao
 * @since 2022-11-24
 */
@ApiModel("标签查询参数")
public class TagQueryDto extends PageParam {
    private static final long serialVersionUID = 1L;

    /**
     * 标签名称
     */
    @ApiModelProperty(value = "标签名称", notes = "模糊查询")
    private String name;

    /**
     * 路径标识
     */
    @ApiModelProperty("路径标识")
    private String slug;

    /**
     * SEO收录状态
     */
    @ApiModelProperty("SEO收录状态")
    private Boolean seoSearch;

    /**
     * 标签状态
     */
    @ApiModelProperty("标签状态")
    private Boolean enabled;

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
