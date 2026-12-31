package com.github.stazxr.zblog.mail.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/** 邮件发送与重试记录表。 */
@TableName("mail_delivery")
public class MailDelivery implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 发送记录ID */
    @com.baomidou.mybatisplus.annotation.TableId(value = "ID", type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Long id;

    /** 脱敏收件地址 */
    private String recipient;

    /** 邮件类型 */
    private String category;

    /** 发送状态 */
    private String result;

    /** 发送结果说明 */
    private String detail;

    /** 失败邮件加密内容，最长保留24小时 */
    private String payload;

    /** 上次失败记录ID */
    private Long parentId;

    /** 发送时间 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private java.time.LocalDateTime createTime;

    /** @return 发送记录ID */
    public Long getId() {
        return id;
    }

    /** @param id 发送记录ID */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return 脱敏收件地址 */
    public String getRecipient() {
        return recipient;
    }

    /** @param recipient 脱敏收件地址 */
    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    /** @return 邮件类型 */
    public String getCategory() {
        return category;
    }

    /** @param category 邮件类型 */
    public void setCategory(String category) {
        this.category = category;
    }

    /** @return 发送状态 */
    public String getResult() {
        return result;
    }

    /** @param result 发送状态 */
    public void setResult(String result) {
        this.result = result;
    }

    /** @return 发送结果说明 */
    public String getDetail() {
        return detail;
    }

    /** @param detail 发送结果说明 */
    public void setDetail(String detail) {
        this.detail = detail;
    }

    /** @return 失败邮件加密内容，最长保留24小时 */
    public String getPayload() {
        return payload;
    }

    /** @param payload 失败邮件加密内容，最长保留24小时 */
    public void setPayload(String payload) {
        this.payload = payload;
    }

    /** @return 上次失败记录ID */
    public Long getParentId() {
        return parentId;
    }

    /** @param parentId 上次失败记录ID */
    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    /** @return 发送时间 */
    public java.time.LocalDateTime getCreateTime() {
        return createTime;
    }

    /** @param createTime 发送时间 */
    public void setCreateTime(java.time.LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
