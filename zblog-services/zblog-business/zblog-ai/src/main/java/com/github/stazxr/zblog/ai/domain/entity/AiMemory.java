package com.github.stazxr.zblog.ai.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/** 小隅用户长期记忆表。 */
@TableName("ai_memory")
public class AiMemory implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 登录用户id */
    @com.baomidou.mybatisplus.annotation.TableId(value = "USER_ID", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private Long userId;

    /** 用户主动设置的称呼和回答偏好 */
    private String preference;

    /** 记忆更新时间 */
    @TableField(fill = FieldFill.UPDATE)
    private java.time.LocalDateTime updateTime;

    /** @return 登录用户id */
    public Long getUserId() {
        return userId;
    }

    /** @param userId 登录用户id */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /** @return 用户主动设置的称呼和回答偏好 */
    public String getPreference() {
        return preference;
    }

    /** @param preference 用户主动设置的称呼和回答偏好 */
    public void setPreference(String preference) {
        this.preference = preference;
    }

    /** @return 记忆更新时间 */
    public java.time.LocalDateTime getUpdateTime() {
        return updateTime;
    }

    /** @param updateTime 记忆更新时间 */
    public void setUpdateTime(java.time.LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
