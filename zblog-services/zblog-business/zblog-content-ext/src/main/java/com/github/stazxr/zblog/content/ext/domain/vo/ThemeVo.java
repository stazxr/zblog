package com.github.stazxr.zblog.content.ext.domain.vo;

import com.github.stazxr.zblog.content.ext.domain.enums.ThemeOwnerType;
import com.github.stazxr.zblog.content.ext.domain.enums.ThemeType;
import com.github.stazxr.zblog.core.base.VersionedVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 主题VO
 *
 * @author SunTao
 * @since 2026-06-14
 */
@ApiModel("主题VO")
public class ThemeVo extends VersionedVo {
    private static final long serialVersionUID = -3434434170467181151L;

    /**
     * 主题id
     */
    @ApiModelProperty("主题id")
    private Long id;

    /**
     * 主题名称
     */
    @ApiModelProperty("主题名称")
    private String themeName;

    /**
     * 主题类型
     */
    @ApiModelProperty("主题类型")
    private ThemeType themeType;

    /**
     * 主题归属
     */
    @ApiModelProperty("主题归属")
    private ThemeOwnerType ownerType;

    /**
     * 所属用户id
     */
    @ApiModelProperty("所属用户id")
    private Long ownerId;

    /**
     * 所属用户名称
     */
    @ApiModelProperty("所属用户名称")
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

    /**
     * 主题预览图
     */
    @ApiModelProperty("主题预览图")
    private String previewCover;

    /**
     * 主题描述
     */
    @ApiModelProperty("主题描述")
    private String description;

    /**
     * 主题强调色，留空时沿用门户配色
     */
    @ApiModelProperty("主题强调色，留空时沿用门户配色")
    private String themeColor;

    /**
     * 封面深色遮罩的不透明度（百分比）
     */
    @ApiModelProperty("封面深色遮罩的不透明度（百分比）")
    private Integer maskOpacity = 35;

    /**
     * 主题封面列表
     */
    @ApiModelProperty("主题封面列表")
    private List<ThemePageVo> pageList;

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

    public ThemeOwnerType getOwnerType() {
        return ownerType;
    }

    public void setOwnerType(ThemeOwnerType ownerType) {
        this.ownerType = ownerType;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public Boolean getDefault() {
        return isDefault;
    }

    public void setDefault(Boolean aDefault) {
        isDefault = aDefault;
    }

    public Boolean getActive() {
        return isActive;
    }

    public void setActive(Boolean active) {
        isActive = active;
    }

    public String getPreviewCover() {
        return previewCover;
    }

    public void setPreviewCover(String previewCover) {
        this.previewCover = previewCover;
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

    public List<ThemePageVo> getPageList() {
        return pageList;
    }

    public void setPageList(List<ThemePageVo> pageList) {
        this.pageList = pageList;
    }
}
