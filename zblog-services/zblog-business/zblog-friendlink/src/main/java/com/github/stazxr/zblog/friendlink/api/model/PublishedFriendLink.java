package com.github.stazxr.zblog.friendlink.api.model;

import com.github.stazxr.zblog.friendlink.util.FriendLinkHotUtils;

import java.time.LocalDateTime;

/** 门户公开友链，不包含申请人的联系方式及审核信息 */
public class PublishedFriendLink {
    private Long id;
    private String name;
    private String url;
    private String logo;
    private String description;
    private Integer linkType;
    private Boolean allowFollow;
    private Integer sort;
    private LocalDateTime createTime;
    private Long clickCount;
    private Integer dayClick;
    private Integer weekClick;
    private Integer monthClick;
    private LocalDateTime lastClickTime;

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

    public Boolean getAllowFollow() {
        return allowFollow;
    }

    public void setAllowFollow(Boolean allowFollow) {
        this.allowFollow = allowFollow;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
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
    /**
     * 计算友链热度
     */
    public Long getHotValue() {
        return FriendLinkHotUtils.calculate(clickCount, dayClick, weekClick, monthClick);
    }
}
