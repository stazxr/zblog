package com.github.stazxr.zblog.ops.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/** 访客IP黑名单表。 */
@TableName("ops_block")
public class OpsBlock implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 标准化后的访客IP */
    @com.baomidou.mybatisplus.annotation.TableId(value = "IP", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private String ip;

    /** 封禁原因 */
    private String reason;

    /** 解封时间，为空表示永久 */
    private java.time.LocalDateTime expires;

    /** 操作用户 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private Long createUser;

    /** 添加时间 */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    private java.time.LocalDateTime createTime;

    /** @return 标准化后的访客IP */
    public String getIp() {
        return ip;
    }

    /** @param ip 标准化后的访客IP */
    public void setIp(String ip) {
        this.ip = ip;
    }

    /** @return 封禁原因 */
    public String getReason() {
        return reason;
    }

    /** @param reason 封禁原因 */
    public void setReason(String reason) {
        this.reason = reason;
    }

    /** @return 解封时间，为空表示永久 */
    public java.time.LocalDateTime getExpires() {
        return expires;
    }

    /** @param expires 解封时间，为空表示永久 */
    public void setExpires(java.time.LocalDateTime expires) {
        this.expires = expires;
    }

    /** @return 操作用户 */
    public Long getCreateUser() {
        return createUser;
    }

    /** @param createUser 操作用户 */
    public void setCreateUser(Long createUser) {
        this.createUser = createUser;
    }

    /** @return 添加时间 */
    public java.time.LocalDateTime getCreateTime() {
        return createTime;
    }

    /** @param createTime 添加时间 */
    public void setCreateTime(java.time.LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
