package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.core.base.VersionedDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * 主题页面DTO
 *
 * @author SunTao
 * @since 2026-06-14
 */
@ApiModel("主题页面DTO")
public class ThemePageDto extends VersionedDto {
    private static final long serialVersionUID = 6923634728898744749L;

    /**
     * 主题页面id
     */
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("主题页面id")
    private Long id;

    /**
     * 主题id
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("主题id")
    private Long themeId;

    /**
     * 页面id
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{THEME_PAGEID_REQUIRED}")
    @ApiModelProperty("页面id")
    private Long pageId;

    /**
     * 页面预览图
     */
    @ApiModelProperty("页面预览图")
    private String pageCover;

    /**
     * 页面预览图id
     */
    @ApiModelProperty("页面预览图id")
    private Long pageCoverId;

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

    public Long getPageCoverId() {
        return pageCoverId;
    }

    public void setPageCoverId(Long pageCoverId) {
        this.pageCoverId = pageCoverId;
    }
}
