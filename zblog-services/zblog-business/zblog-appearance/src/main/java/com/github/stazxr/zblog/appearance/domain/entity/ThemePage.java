package com.github.stazxr.zblog.appearance.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.core.base.BaseEntity;

/**
 * 主题页面
 *
 * @author SunTao
 * @since 2026-06-14
 */
@TableName("theme_page")
public class ThemePage extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主题页面id
     */
    @TableId
    private Long id;

    /**
     * 主题编号
     */
    private Long themeId;

    /**
     * 页面编号
     */
    private Long pageId;

    /**
     * 页面预览图
     */
    private String pageCover;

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

    public String getPageCover() {
        return pageCover;
    }

    public void setPageCover(String pageCover) {
        this.pageCover = pageCover;
    }
}
