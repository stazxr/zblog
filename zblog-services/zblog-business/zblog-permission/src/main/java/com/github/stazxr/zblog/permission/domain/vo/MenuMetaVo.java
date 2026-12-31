package com.github.stazxr.zblog.permission.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 菜单元数据
 *
 * @author SunTao
 * @since 2022-06-30
 */
@ApiModel("菜单元数据VO")
public class MenuMetaVo implements Serializable {
    private static final long serialVersionUID = 3496417467290425962L;

    public MenuMetaVo() {
    }

    public MenuMetaVo(String title, String icon, Boolean cache, Boolean breadcrumb) {
        this.title = title;
        this.icon = icon;
        this.cache = cache;
        this.breadcrumb = breadcrumb;
    }

    /**
     * 菜单标题
     */
    @ApiModelProperty("菜单标题")
    private String title;

    /**
     * 菜单图标
     */
    @ApiModelProperty("菜单图标")
    private String icon;

    /**
     * 是否开启缓存（前端缓存）
     */
    @ApiModelProperty("是否开启缓存")
    private Boolean cache;

    /**
     * 是否展示面包屑
     */
    @ApiModelProperty("是否展示面包屑")
    private Boolean breadcrumb;

    /**
     * 是否固定在标签栏，默认 false
     */
    @ApiModelProperty("是否固定在标签栏")
    private Boolean affix;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Boolean getCache() {
        return cache;
    }

    public void setCache(Boolean cache) {
        this.cache = cache;
    }

    public Boolean getBreadcrumb() {
        return breadcrumb;
    }

    public void setBreadcrumb(Boolean breadcrumb) {
        this.breadcrumb = breadcrumb;
    }

    public Boolean getAffix() {
        return affix;
    }

    public void setAffix(Boolean affix) {
        this.affix = affix;
    }
}
