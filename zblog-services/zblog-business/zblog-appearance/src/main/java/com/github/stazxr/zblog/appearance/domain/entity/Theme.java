package com.github.stazxr.zblog.appearance.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.appearance.domain.enums.ThemeOwnerType;
import com.github.stazxr.zblog.appearance.domain.enums.ThemeType;
import com.github.stazxr.zblog.core.base.BaseEntity;

/**
 * 主题
 *
 * <p>
 * 系统主题：
 * OWNER_TYPE=SYSTEM
 *
 * 用户主题：
 * OWNER_TYPE=USER
 * OWNER_ID=用户ID
 * </p>
 *
 * <p>
 * 系统主题可设置默认主题(IS_DEFAULT)
 * 用户主题可设置激活主题(IS_ACTIVE)
 * </p>
 *
 * @author SunTao
 * @since 2026-06-14
 */
@TableName("theme")
public class Theme extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 主题id
     */
    @TableId
    private Long id;

    /**
     * 主题名称
     */
    private String themeName;

    /**
     * 主题类型
     */
    private ThemeType themeType;

    /**
     * 主题归属
     */
    private ThemeOwnerType ownerType;

    /**
     * 所属用户
     */
    private Long ownerId;

    /**
     * 是否默认主题
     */
    private Boolean isDefault;

    /**
     * 是否激活主题
     */
    private Boolean isActive;

    /**
     * 主题预览图
     */
    private String previewCover;

    /**
     * 主题描述
     */
    private String description;

    /** 主题强调色，留空时沿用门户配色 */
    private String themeColor;

    /** 封面深色遮罩的不透明度（百分比） */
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
}
