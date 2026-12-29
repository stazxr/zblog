package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.content.ext.domain.enums.ThemeType;
import com.github.stazxr.zblog.core.base.VersionedDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Min;
import javax.validation.constraints.Max;
import javax.validation.constraints.NotNull;

/**
 * 主题DTO
 *
 * @author SunTao
 * @since 2026-06-14
 */
@ApiModel("主题DTO")
public class ThemeDto extends VersionedDto {
    private static final long serialVersionUID = -3434434170467181151L;

    /**
     * 主题id
     */
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("主题id")
    private Long id;

    /**
     * 主题名称
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{THEME_THEMENAME_REQUIRED}")
    @ApiModelProperty("主题名称")
    private String themeName;

    /**
     * 主题类型
     */
    @NotNull(groups = Create.class, message = "{THEME_THEMETYPE_REQUIRED}")
    @ApiModelProperty("主题类型")
    private ThemeType themeType;

    /**
     * 主题预览图
     */
    @ApiModelProperty("主题预览图")
    private String previewCover;

    /**
     * 主题预览图id
     */
    @ApiModelProperty("主题预览图id")
    private Long previewCoverId;

    /**
     * 主题描述
     */
    @ApiModelProperty("主题描述")
    private String description;

    /**
     * 主题强调色，留空时沿用门户配色
     */
    @Pattern(regexp = "^#[a-fA-F0-9]{6}$", groups = {Create.class, Update.class})
    @ApiModelProperty("主题强调色，留空时沿用门户配色")
    private String themeColor;

    /**
     * 封面深色遮罩的不透明度（百分比）
     */
    @Min(value = 0, groups = {Create.class, Update.class})
    @Max(value = 100, groups = {Create.class, Update.class})
    @ApiModelProperty("封面深色遮罩的不透明度（百分比）")
    private Integer maskOpacity = 35;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getThemeName() {
        return themeName;
    }

    public void setThemeName(String themeName) {
        this.themeName = themeName;
    }

    public ThemeType getThemeType() {
        return themeType;
    }

    public void setThemeType(ThemeType themeType) {
        this.themeType = themeType;
    }

    public String getPreviewCover() {
        return previewCover;
    }

    public void setPreviewCover(String previewCover) {
        this.previewCover = previewCover;
    }

    public Long getPreviewCoverId() {
        return previewCoverId;
    }

    public void setPreviewCoverId(Long previewCoverId) {
        this.previewCoverId = previewCoverId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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
