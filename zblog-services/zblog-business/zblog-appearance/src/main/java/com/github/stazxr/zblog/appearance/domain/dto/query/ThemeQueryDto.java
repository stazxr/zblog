package com.github.stazxr.zblog.appearance.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 主题查询参数
 *
 * @author SunTao
 * @since 2026-06-14
 */
@ApiModel("主题查询参数")
public class ThemeQueryDto extends PageParam {
    private static final long serialVersionUID = 1L;

    /**
     * 主题名称
     */
    @ApiModelProperty("主题名称")
    private String themeName;

    /**
     * 主题类型
     */
    @ApiModelProperty("主题类型")
    private String themeType;

    /**
     * 主题归属
     */
    @ApiModelProperty("主题归属")
    private String ownerType;

    /**
     * 主题所有者名称
     */
    @ApiModelProperty("主题所有者名称")
    private String ownerName;

    /**
     * 是否默认主题
     */
    @ApiModelProperty("是否默认主题")
    private Boolean isDefault;

    /**
     * 是否激活主题
     */
    @ApiModelProperty("是否激活主题")
    private Boolean isActive;

    public String getThemeName() {
        return themeName;
    }

    public void setThemeName(String themeName) {
        this.themeName = themeName;
    }

    public String getThemeType() {
        return themeType;
    }

    public void setThemeType(String themeType) {
        this.themeType = themeType;
    }

    public String getOwnerType() {
        return ownerType;
    }

    public void setOwnerType(String ownerType) {
        this.ownerType = ownerType;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public Boolean getIsDefault() {
        return isDefault;
    }

    public void setIsDefault(Boolean isDefault) {
        this.isDefault = isDefault;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
}
