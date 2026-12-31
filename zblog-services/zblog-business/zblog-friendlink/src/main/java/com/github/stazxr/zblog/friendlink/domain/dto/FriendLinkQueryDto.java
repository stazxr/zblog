package com.github.stazxr.zblog.friendlink.domain.dto;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 友链查询参数
 *
 * @author SunTao
 * @since 2026-04-15
 */
@ApiModel("友链查询参数")
public class FriendLinkQueryDto extends PageParam {
    private static final long serialVersionUID = 1L;

    /**
     * 网站名称
     */
    @ApiModelProperty("网站名称")
    private String name;

    /**
     * 网站地址
     */
    @ApiModelProperty("网站地址")
    private String url;

    /**
     * 友链类型
     */
    @ApiModelProperty("友链类型")
    private Integer linkType;

    /**
     * 友链状态
     */
    @ApiModelProperty("友链状态")
    private Integer status;

    /**
     * 是否展示
     */
    @ApiModelProperty("是否展示")
    private Boolean isVisible;

    /**
     * 是否允许传递SEO权重
     */
    @ApiModelProperty("是否允许传递SEO权重")
    private Boolean allowFollow;

    /**
     * 是否开启健康检测
     */
    @ApiModelProperty("是否开启健康检测")
    private Boolean checkEnabled;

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

    public Integer getLinkType() {
        return linkType;
    }

    public void setLinkType(Integer linkType) {
        this.linkType = linkType;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Boolean getIsVisible() {
        return isVisible;
    }

    public void setIsVisible(Boolean isVisible) {
        this.isVisible = isVisible;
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
}
