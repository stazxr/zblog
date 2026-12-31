package com.github.stazxr.zblog.notification.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 后台消息收件及回执表。 */
@TableName("ops_notice_read")
public class OpsNoticeRead implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 接收用户id */
    private Long userId;

    /** 消息id */
    private Long noticeId;

    /** 首次阅读时间，空表示未读 */
    private java.time.LocalDateTime readTime;

    /** 用户确认时间 */
    private java.time.LocalDateTime ackTime;

    /** @return 接收用户id */
    public Long getUserId() {
        return userId;
    }

    /** @param userId 接收用户id */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /** @return 消息id */
    public Long getNoticeId() {
        return noticeId;
    }

    /** @param noticeId 消息id */
    public void setNoticeId(Long noticeId) {
        this.noticeId = noticeId;
    }

    /** @return 首次阅读时间，空表示未读 */
    public java.time.LocalDateTime getReadTime() {
        return readTime;
    }

    /** @param readTime 首次阅读时间，空表示未读 */
    public void setReadTime(java.time.LocalDateTime readTime) {
        this.readTime = readTime;
    }

    /** @return 用户确认时间 */
    public java.time.LocalDateTime getAckTime() {
        return ackTime;
    }

    /** @param ackTime 用户确认时间 */
    public void setAckTime(java.time.LocalDateTime ackTime) {
        this.ackTime = ackTime;
    }
}
