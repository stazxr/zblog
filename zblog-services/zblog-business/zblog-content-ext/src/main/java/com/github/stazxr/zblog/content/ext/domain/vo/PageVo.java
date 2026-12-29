package com.github.stazxr.zblog.content.ext.domain.vo;

import com.github.stazxr.zblog.content.ext.domain.enums.PageDisplayMode;
import com.github.stazxr.zblog.core.base.VersionedVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 页面VO
 *
 * @author SunTao
 * @since 2026-06-12
 */
@ApiModel("页面VO")
public class PageVo extends VersionedVo {
    private static final long serialVersionUID = -2547228956874761989L;

    /**
     * 页面id
     */
    @ApiModelProperty("页面id")
    private Long id;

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
    private PageDisplayMode displayMode;

    /**
     * 页面排序
     */
    @ApiModelProperty("页面排序")
    private Integer pageSort;

    /**
     * 横幅高度（像素），0 使用页面推荐高度
     */
    @ApiModelProperty("横幅高度（像素），0 使用页面推荐高度")
    private Integer bannerHeight = 0;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public PageDisplayMode getDisplayMode() {
        return displayMode;
    }

    public void setDisplayMode(PageDisplayMode displayMode) {
        this.displayMode = displayMode;
    }

    public Integer getPageSort() {
        return pageSort;
    }

    public void setPageSort(Integer pageSort) {
        this.pageSort = pageSort;
    }

    public Integer getBannerHeight() {
        return bannerHeight;
    }

    public void setBannerHeight(Integer bannerHeight) {
        this.bannerHeight = bannerHeight;
    }
}
