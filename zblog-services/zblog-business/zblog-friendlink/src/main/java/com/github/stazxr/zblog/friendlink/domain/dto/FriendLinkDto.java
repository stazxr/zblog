package com.github.stazxr.zblog.friendlink.domain.dto;

import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.core.base.VersionedDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Null;
import javax.validation.constraints.Size;
import javax.validation.constraints.NotNull;

/**
 * 友链DTO
 *
 * @author SunTao
 * @since 2021-03-16
 */
@ApiModel("友链DTO")
public class FriendLinkDto extends VersionedDto {
    private static final long serialVersionUID = 1L;

    /**
     * 友链id
     */
    @Null(groups = Create.class, message = "{TECH_PARAM_INVALID1}")
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("友链id")
    private Long id;

    /**
     * 网站名称
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{FRIEND_LINK_NAME_REQUIRED}")
    @ApiModelProperty("网站名称")
    @Size(max = 100, groups = {Create.class, Update.class}, message = "{TECH_PARAM_INVALID1}")
    private String name;

    /**
     * 网站地址
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{FRIEND_LINK_URL_REQUIRED}")
    @ApiModelProperty("网站地址")
    @Size(max = 500, groups = {Create.class, Update.class}, message = "{TECH_PARAM_INVALID1}")
    private String url;

    /**
     * 网站Logo
     */
    @ApiModelProperty("网站Logo")
    @Size(max = 500, groups = {Create.class, Update.class}, message = "{TECH_PARAM_INVALID1}")
    private String logo;

    /**
     * 网站描述
     */
    @ApiModelProperty("网站描述")
    @Size(max = 255, groups = {Create.class, Update.class}, message = "{TECH_PARAM_INVALID1}")
    private String description;

    /**
     * 友链类型
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{FRIEND_LINK_TYPE_REQUIRED}")
    @ApiModelProperty("友链类型")
    private Integer linkType;

    /**
     * 申请人邮箱
     */
    @ApiModelProperty("申请人邮箱")
    @Size(max = 100, groups = {Create.class, Update.class}, message = "{TECH_PARAM_INVALID1}")
    private String email;

    /**
     * 联系方式（QQ/微信等）
     */
    @ApiModelProperty("联系方式（QQ/微信等）")
    @Size(max = 100, groups = {Create.class, Update.class}, message = "{TECH_PARAM_INVALID1}")
    private String contact;

    /**
     * 是否展示
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{FRIEND_LINK_VISIBLE_REQUIRED}")
    @ApiModelProperty("是否展示")
    private Boolean isVisible;

    /**
     * 是否允许传递SEO权重
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{FRIEND_LINK_FOLLOW_REQUIRED}")
    @ApiModelProperty("是否允许传递SEO权重")
    private Boolean allowFollow;

    /**
     * 是否开启健康检测
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{FRIEND_LINK_CHECK_REQUIRED}")
    @ApiModelProperty("是否开启健康检测")
    private Boolean checkEnabled;

    /**
     * 排序值（越大越靠前）
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{PARAM_SORT_REQUIRED}")
    @Min(value = 0, groups = {Create.class, Update.class}, message = "{PARAM_SORT_MIN0}")
    @Max(value = 99999, groups = {Create.class, Update.class}, message = "{PARAM_SORT_MAX99999}")
    @ApiModelProperty("排序值（越大越靠前）")
    private Integer sort;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getLinkType() {
        return linkType;
    }

    public void setLinkType(Integer linkType) {
        this.linkType = linkType;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public Boolean getIsVisible() {
        return isVisible;
    }

    public void setIsVisible(Boolean visible) {
        isVisible = visible;
    }

    public Boolean getAllowFollow() {
        return allowFollow;
    }

    public void setAllowFollow(Boolean allowFollow) {
        this.allowFollow = allowFollow;
    }

    public Boolean getCheckEnabled() {
        return checkEnabled;
    }

    public void setCheckEnabled(Boolean checkEnabled) {
        this.checkEnabled = checkEnabled;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }
}
