package com.github.stazxr.zblog.site.domain.dto;

import com.github.stazxr.zblog.core.base.VersionedDto;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;

/**
 * 网站链接配置DTO
 *
 * @author SunTao
 * @since 2026-08-22
 */
@ApiModel("网站链接配置DTO")
public class WebsiteLinkConfigDto extends VersionedDto {
    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Null(groups = Create.class, message = "{TECH_PARAM_INVALID1}")
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("网站链接配置id")
    private Long id;

    /**
     * 链接名称
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{WEBSITE_LINK_NAME_REQUIRED}")
    @ApiModelProperty("链接名称")
    private String linkName;

    /**
     * 链接类型
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{WEBSITE_LINK_TYPE_REQUIRED}")
    @ApiModelProperty("链接类型")
    private String linkType;

    /**
     * 链接地址
     */
    @ApiModelProperty("链接地址")
    private String linkUrl;

    /**
     * 图标
     */
    @ApiModelProperty("图标")
    private String linkIcon;

    /**
     * 排序
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{PARAM_SORT_REQUIRED}")
    @Min(value = 1, groups = {Create.class, Update.class}, message = "{PARAM_SORT_MIN1}")
    @Max(value = 99999, groups = {Create.class, Update.class}, message = "{PARAM_SORT_MAX99999}")
    @ApiModelProperty("排序")
    private Integer sort;

    /**
     * 是否启用
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{WEBSITE_LINK_ENABLED_REQUIRED}")
    @ApiModelProperty("是否启用")
    private Boolean enabled;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getLinkName() {
        return linkName;
    }

    public void setLinkName(String linkName) {
        this.linkName = linkName;
    }

    public String getLinkType() {
        return linkType;
    }

    public void setLinkType(String linkType) {
        this.linkType = linkType;
    }

    public String getLinkUrl() {
        return linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public String getLinkIcon() {
        return linkIcon;
    }

    public void setLinkIcon(String linkIcon) {
        this.linkIcon = linkIcon;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
