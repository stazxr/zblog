package com.github.stazxr.zblog.content.ext.domain.vo;

import com.github.stazxr.zblog.content.ext.util.FriendLinkHotUtils;
import com.github.stazxr.zblog.core.base.VersionedVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

/**
 * 友链VO
 *
 * @author SunTao
 * @since 2021-03-16
 */
@ApiModel("友链VO")
public class FriendLinkVo extends VersionedVo {
    private static final long serialVersionUID = 9022736711594848655L;

    /**
     * 友链id
     */
    @ApiModelProperty("友链id")
    private Long id;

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
     * 网站Logo
     */
    @ApiModelProperty("网站Logo")
    private String logo;

    /**
     * 网站描述
     */
    @ApiModelProperty("网站描述")
    private String description;

    /**
     * 友链类型
     */
    @ApiModelProperty("友链类型")
    private Integer linkType;

    /**
     * 申请人邮箱
     */
    @ApiModelProperty("申请人邮箱")
    private String email;

    /**
     * 联系方式（QQ/微信等）
     */
    @ApiModelProperty("联系方式（QQ/微信等）")
    private String contact;

    /**
     * 审批状态
     */
    @ApiModelProperty("审批状态")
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

    /**
     * 排序值（越大越靠前）
     */
    @ApiModelProperty("排序值（越大越靠前）")
    private Integer sort;

    /**
     * 总点击数
     */
    @ApiModelProperty("总点击数")
    private Long clickCount;

    /**
     * 日点击数
     */
    @ApiModelProperty("日点击数")
    private Integer dayClick;

    /**
     * 周点击数
     */
    @ApiModelProperty("周点击数")
    private Integer weekClick;

    /**
     * 月点击数
     */
    @ApiModelProperty("月点击数")
    private Integer monthClick;

    /**
     * 上次访问时间
     */
    @ApiModelProperty("上次访问时间")
    private LocalDateTime lastClickTime;

    /**
     * 健康检测结果
     */
    @ApiModelProperty("健康检测结果")
    private Boolean checkStatus;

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

    public Boolean getVisible() {
        return isVisible;
    }

    public void setVisible(Boolean visible) {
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

    public Long getClickCount() {
        return clickCount;
    }

    public void setClickCount(Long clickCount) {
        this.clickCount = clickCount;
    }

    public Integer getDayClick() {
        return dayClick;
    }

    public void setDayClick(Integer dayClick) {
        this.dayClick = dayClick;
    }

    public Integer getWeekClick() {
        return weekClick;
    }

    public void setWeekClick(Integer weekClick) {
        this.weekClick = weekClick;
    }

    public Integer getMonthClick() {
        return monthClick;
    }

    public void setMonthClick(Integer monthClick) {
        this.monthClick = monthClick;
    }

    public LocalDateTime getLastClickTime() {
        return lastClickTime;
    }

    public void setLastClickTime(LocalDateTime lastClickTime) {
        this.lastClickTime = lastClickTime;
    }

    public Boolean getCheckStatus() {
        return checkStatus;
    }

    public void setCheckStatus(Boolean checkStatus) {
        this.checkStatus = checkStatus;
    }

    /**
     * 计算友链热度
     */
    public Long getHotValue() {
        return FriendLinkHotUtils.calculate(clickCount, dayClick, weekClick, monthClick);
    }
}
