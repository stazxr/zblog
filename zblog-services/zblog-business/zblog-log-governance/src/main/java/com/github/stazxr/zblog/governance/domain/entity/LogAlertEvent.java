package com.github.stazxr.zblog.governance.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/** 日志告警与恢复历史。 */
@TableName("log_alert_event")
public class LogAlertEvent implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 流水号 */
    @com.baomidou.mybatisplus.annotation.TableId(value = "ID", type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Long id;

    /** 告警事件标识 */
    private String eventKey;

    /** 事件类型 */
    private String title;

    /** 事件摘要 */
    private String detail;

    /** 站内通知提交状态 */
    private String station;

    /** 邮件提交状态 */
    private String mail;

    /** 发生时间 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private java.time.LocalDateTime createTime;

    /** @return 流水号 */
    public Long getId() {
        return id;
    }

    /** @param id 流水号 */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return 告警事件标识 */
    public String getEventKey() {
        return eventKey;
    }

    /** @param eventKey 告警事件标识 */
    public void setEventKey(String eventKey) {
        this.eventKey = eventKey;
    }

    /** @return 事件类型 */
    public String getTitle() {
        return title;
    }

    /** @param title 事件类型 */
    public void setTitle(String title) {
        this.title = title;
    }

    /** @return 事件摘要 */
    public String getDetail() {
        return detail;
    }

    /** @param detail 事件摘要 */
    public void setDetail(String detail) {
        this.detail = detail;
    }

    /** @return 站内通知提交状态 */
    public String getStation() {
        return station;
    }

    /** @param station 站内通知提交状态 */
    public void setStation(String station) {
        this.station = station;
    }

    /** @return 邮件提交状态 */
    public String getMail() {
        return mail;
    }

    /** @param mail 邮件提交状态 */
    public void setMail(String mail) {
        this.mail = mail;
    }

    /** @return 发生时间 */
    public java.time.LocalDateTime getCreateTime() {
        return createTime;
    }

    /** @param createTime 发生时间 */
    public void setCreateTime(java.time.LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
