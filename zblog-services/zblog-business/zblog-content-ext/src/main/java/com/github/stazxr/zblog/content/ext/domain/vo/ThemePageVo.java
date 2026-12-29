package com.github.stazxr.zblog.content.ext.domain.vo;

import com.github.stazxr.zblog.core.base.VersionedVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 主题页面VO
 *
 * @author SunTao
 * @since 2026-06-14
 */
@ApiModel("主题页面VO")
public class ThemePageVo extends VersionedVo {
    private static final long serialVersionUID = 1491930301706205484L;

    /**
     * 主题页面id
     */
    @ApiModelProperty("主题页面id")
    private Long id;

    /**
     * 主题id
     */
    @ApiModelProperty("主题id")
    private Long themeId;

    /**
     * 页面id
     */
    @ApiModelProperty("页面id")
    private Long pageId;

    /**
     * 页面名称
     */
    @ApiModelProperty("页面名称")
    private String pageName;

    /**
     * 页面标签
     */
    @ApiModelProperty("页面标签")
    private String pageLabel;

    /**
     * 页面展示模式
     */
    @ApiModelProperty("页面展示模式")
    private String displayMode;

    /**
     * 页面预览图
     */
    @ApiModelProperty("页面预览图")
    private String pageCover;

    /**
     * 页面横幅高度，0 为自动
     */
    @ApiModelProperty("页面横幅高度")
    private Integer bannerHeight;

    /**
     * 当前主题强调色
     */
    @ApiModelProperty("当前主题强调色")
    private String themeColor;

    /**
     * 遮罩不透明度百分比
     */
    @ApiModelProperty("遮罩不透明度百分比")
    private Integer maskOpacity;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getThemeId() {
        return themeId;
    }

    public void setThemeId(Long themeId) {
        this.themeId = themeId;
    }

    public Long getPageId() {
        return pageId;
    }

    public void setPageId(Long pageId) {
        this.pageId = pageId;
    }

    public String getPageName() {
        return pageName;
    }

    public void setPageName(String pageName) {
        this.pageName = pageName;
    }

    public String getPageLabel() {
        return pageLabel;
    }

    public void setPageLabel(String pageLabel) {
        this.pageLabel = pageLabel;
    }

    public String getDisplayMode() {
        return displayMode;
    }

    public void setDisplayMode(String displayMode) {
        this.displayMode = displayMode;
    }

    public String getPageCover() {
        return pageCover;
    }

    public void setPageCover(String pageCover) {
        this.pageCover = pageCover;
    }

    public Integer getBannerHeight() {
        return bannerHeight;
    }

    public void setBannerHeight(Integer bannerHeight) {
        this.bannerHeight = bannerHeight;
    }

    public String getThemeColor() {
        return themeColor;
    }

    public void setThemeColor(String themeColor) {
        this.themeColor = themeColor;
    }

    public Integer getMaskOpacity() {
        return maskOpacity;
    }

    public void setMaskOpacity(Integer maskOpacity) {
        this.maskOpacity = maskOpacity;
    }
}
