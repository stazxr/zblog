package com.github.stazxr.zblog.barrage.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 弹幕点赞
 *
 * @author SunTao
 * @since 2026-07-20
 */
@TableName("barrage_message_like")
public class BarrageMessageLike implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 弹幕点赞id
     */
    @TableId
    private Long id;

    /**
     * 弹幕id
     */
    private Long barrageMessageId;

    /**
     * 用户id
     */
    private Long userId;

    /**
     * 访客id
     */
    private String visitorId;

    /**
     * ip
     */
    private String ip;

    /**
     * 用户代理
     */
    private String userAgent;

    /**
     * 点赞时间
     */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBarrageMessageId() {
        return barrageMessageId;
    }

    public void setBarrageMessageId(Long barrageMessageId) {
        this.barrageMessageId = barrageMessageId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getVisitorId() {
        return visitorId;
    }

    public void setVisitorId(String visitorId) {
        this.visitorId = visitorId;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getUserAgent() {
        return userAgent;
    }

    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
