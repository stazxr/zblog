package com.github.stazxr.zblog.notification.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/** 后台消息通知表。 */
@TableName("ops_notice")
public class OpsNotice implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 消息id */
    @com.baomidou.mybatisplus.annotation.TableId(value = "ID", type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Long id;

    /** 消息分类（备份、服务检查、访问防护、公告） */
    private String kind;

    /** 站内路径或 HTTPS 链接 */
    private String linkUrl;

    /** 是否需要手动确认 */
    private Integer requireAck;

    /** 投递状态 */
    private String deliveryStatus;

    /** 最近一次投递时间 */
    private java.time.LocalDateTime deliveryTime;

    /** 消息标题 */
    private String title;

    /** 消息正文 */
    private String content;

    /** 指定收件人，空表示广播 */
    private Long recipientId;

    /** 创建用户，0为系统 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private Long createUser;

    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private java.time.LocalDateTime createTime;

    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }

    /** @return 消息id */
    public Long getId() {
        return id;
    }

    /** @param id 消息id */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return 消息分类（备份、服务检查、访问防护、公告） */
    public String getKind() {
        return kind;
    }

    /** @param kind 消息分类（备份、服务检查、访问防护、公告） */
    public void setKind(String kind) {
        this.kind = kind;
    }

    /** @return 站内路径或 HTTPS 链接 */
    public String getLinkUrl() {
        return linkUrl;
    }

    /** @param linkUrl 站内路径或 HTTPS 链接 */
    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    /** @return 是否需要手动确认 */
    public Integer getRequireAck() {
        return requireAck;
    }

    /** @param requireAck 是否需要手动确认 */
    public void setRequireAck(Integer requireAck) {
        this.requireAck = requireAck;
    }

    /** @return 投递状态 */
    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    /** @param deliveryStatus 投递状态 */
    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    /** @return 最近一次投递时间 */
    public java.time.LocalDateTime getDeliveryTime() {
        return deliveryTime;
    }

    /** @param deliveryTime 最近一次投递时间 */
    public void setDeliveryTime(java.time.LocalDateTime deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    /** @return 消息标题 */
    public String getTitle() {
        return title;
    }

    /** @param title 消息标题 */
    public void setTitle(String title) {
        this.title = title;
    }

    /** @return 消息正文 */
    public String getContent() {
        return content;
    }

    /** @param content 消息正文 */
    public void setContent(String content) {
        this.content = content;
    }

    /** @return 创建用户，0为系统 */
    public Long getCreateUser() {
        return createUser;
    }

    /** @param createUser 创建用户，0为系统 */
    public void setCreateUser(Long createUser) {
        this.createUser = createUser;
    }

    /** @return 创建时间 */
    public java.time.LocalDateTime getCreateTime() {
        return createTime;
    }

    /** @param createTime 创建时间 */
    public void setCreateTime(java.time.LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
