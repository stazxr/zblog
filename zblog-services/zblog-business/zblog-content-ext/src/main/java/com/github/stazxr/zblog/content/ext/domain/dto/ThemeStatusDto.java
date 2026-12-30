package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.core.base.VersionedDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * 主题状态DTO
 *
 * @author SunTao
 * @since 2026-06-23
 */
@ApiModel("主题状态DTO")
public class ThemeStatusDto extends VersionedDto {
    private static final long serialVersionUID = -3434434170467181151L;

    /**
     * 主题id
     */
    @NotNull(message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("主题id")
    private Long themeId;

    /**
     * 主题状态
     */
    @NotNull(message = "{THEME_STATUS_REQUIRED}")
    @ApiModelProperty("主题状态")
    private Boolean status;

    public Long getThemeId() {
        return themeId;
    }

    public void setThemeId(Long themeId) {
        this.themeId = themeId;
    }

    public Boolean getStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }
}
