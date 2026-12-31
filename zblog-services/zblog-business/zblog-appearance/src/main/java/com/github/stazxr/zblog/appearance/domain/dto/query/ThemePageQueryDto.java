package com.github.stazxr.zblog.appearance.domain.dto.query;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 主题页面查询参数
 *
 * @author SunTao
 * @since 2026-06-25
 */
@ApiModel("主题页面查询参数")
public class ThemePageQueryDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 主题id
     */
    @ApiModelProperty("主题id")
    private Long themeId;

    public Long getThemeId() {
        return themeId;
    }

    public void setThemeId(Long themeId) {
        this.themeId = themeId;
    }
}
