package com.github.stazxr.zblog.friendlink.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.core.base.BaseEntity;

/**
 * 友链
 *
 * @author SunTao
 * @since 2021-03-16
 */
@TableName("friend_link")
public class FriendLink extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 友链id
     */
    @TableId
    private Long id;

    /**
     * 网站名称
     */
    private String name;

    /**
     * 网站地址
     */
    private String url;

    /**
     * 网站Logo
     */
    private String logo;

    /**
     * 网站描述
     */
    private String description;

    /**
     * 友链类型
     */
    private Integer linkType;

    /**
     * 申请人邮箱
     */
    private String email;

    /**
     * 联系方式（QQ/微信等）
     */
    private String contact;

    /**
     * 审批状态
     */
    private Integer status;

    /**
     * 是否展示
     */
    private Boolean isVisible;

    /**
     * 是否允许传递SEO权重
     */
    private Boolean allowFollow;

    /**
     * 是否开启健康检测
     */
    private Boolean checkEnabled;

    /**
     * 排序值（越大越靠前）
     */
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

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }
}
