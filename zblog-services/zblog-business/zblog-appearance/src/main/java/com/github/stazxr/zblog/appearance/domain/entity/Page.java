package com.github.stazxr.zblog.appearance.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.appearance.domain.enums.PageDisplayMode;
import com.github.stazxr.zblog.core.base.BaseEntity;

/**
 * 页面
 *
 * @author SunTao
 * @since 2026-06-12
 */
@TableName("page")
public class Page extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 页面id
     */
    @TableId
    private Long id;

    /**
     * 页面名称
     */
    private String pageName;

    /**
     * 页面标签
     */
    private String pageLabel;

    /**
     * 页面展示模式
     */
    private PageDisplayMode displayMode;

    /**
     * 页面排序
     */
    private Integer pageSort;

    /** 横幅高度（像素），0 使用页面推荐高度 */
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
