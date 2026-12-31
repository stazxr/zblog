package com.github.stazxr.zblog.friendlink.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 友链统计信息
 *
 * @author SunTao
 * @since 2026-08-30
 */
@TableName("friend_link_stat")
public class FriendLinkStat implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 友链id
     */
    @TableId
    private Long linkId;

    /**
     * 总点击数
     */
    private Long clickCount;

    /**
     * 日点击数
     */
    private Integer dayClick;

    /**
     * 周点击数
     */
    private Integer weekClick;

    /**
     * 月点击数
     */
    private Integer monthClick;

    /**
     * 上次访问时间
     */
    private LocalDateTime lastClickTime;

    public Long getLinkId() {
        return linkId;
    }

    public void setLinkId(Long linkId) {
        this.linkId = linkId;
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
}
