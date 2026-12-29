package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.content.ext.domain.enums.PageDisplayMode;
import com.github.stazxr.zblog.core.base.VersionedDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 页面DTO
 *
 * @author SunTao
 * @since 2026-06-12
 */
@ApiModel("页面DTO")
public class PageDto extends VersionedDto {
    private static final long serialVersionUID = -7906206907400313717L;

    /**
     * 页面id
     */
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("页面id")
    private Long id;

    /**
     * 页面名称
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{PAGE_PAGENAME_REQUIRED}")
    @ApiModelProperty("页面名称")
    private String pageName;

    /**
     * 页面标签
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{PAGE_PAGELABEL_REQUIRED}")
    @ApiModelProperty("页面标签")
    private String pageLabel;

    /**
     * 页面展示模式
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{PAGE_DISPLAYMODE_REQUIRED}")
    @ApiModelProperty("页面展示模式")
    private PageDisplayMode displayMode;

    /**
     * 页面排序
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{PARAM_SORT_REQUIRED}")
    @Min(value = 0, groups = {Create.class, Update.class})
    @Max(value = 99999, groups = {Create.class, Update.class}, message = "{PARAM_SORT_MAX99999}")
    @ApiModelProperty("页面排序")
    private Integer pageSort;

    /**
     * 横幅高度（像素），0 使用页面推荐高度
     */
    @Min(value = 0, groups = {Create.class, Update.class})
    @Max(value = 900, groups = {Create.class, Update.class})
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
