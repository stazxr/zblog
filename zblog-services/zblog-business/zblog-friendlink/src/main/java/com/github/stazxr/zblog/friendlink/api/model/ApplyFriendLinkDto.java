package com.github.stazxr.zblog.friendlink.api.model;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 友链申请信息
 *
 * @author SunTao
 * @since 2026-08-25
 */
@ApiModel("友链申请DTO")
public class ApplyFriendLinkDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    /**
     * 网站名称
     */
    @NotBlank(message = "{PORTAL_FRIEND_LINK_NAME_REQUIRED}")
    @ApiModelProperty("网站名称")
    @Size(max = 100, message = "{TECH_PARAM_INVALID1}")
    private String name;

    /**
     * 网站地址
     */
    @NotBlank(message = "{PORTAL_FRIEND_LINK_URL_REQUIRED}")
    @ApiModelProperty("网站地址")
    @Size(max = 500, message = "{TECH_PARAM_INVALID1}")
    private String url;

    /**
     * 网站Logo
     */
    @NotBlank(message = "{PORTAL_FRIEND_LINK_LOGO_REQUIRED}")
    @ApiModelProperty("网站Logo")
    @Size(max = 500, message = "{TECH_PARAM_INVALID1}")
    private String logo;

    /**
     * 网站描述
     */
    @NotBlank(message = "{PORTAL_FRIEND_LINK_DESCRIPTION_REQUIRED}")
    @ApiModelProperty("网站描述")
    @Size(max = 255, message = "{TECH_PARAM_INVALID1}")
    private String description;

    /**
     * 申请人邮箱
     */
    @ApiModelProperty("申请人邮箱")
    @Size(max = 100, message = "{TECH_PARAM_INVALID1}")
    private String email;

    /**
     * 申请人联系方式
     */
    @ApiModelProperty("申请人联系方式")
    @Size(max = 100, message = "{TECH_PARAM_INVALID1}")
    private String contact;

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
}
