package com.github.stazxr.zblog.core.base;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

/**
 * 记录创建和最后修改信息，不要求业务表具有乐观锁字段
 *
 * @param <T> 当前模型类型
 *
 * @author SunTao
 * @since 2026-12-30
 */
public abstract class BaseAuditEntity<T extends BaseAuditEntity<T>> extends BaseCreateEntity<T> {
    private static final long serialVersionUID = 1L;

    /**
     * 更新用户编号
     */
    @TableField(fill = FieldFill.UPDATE)
    @ApiModelProperty(hidden = true)
    private Long updateUser;

    /**
     * 更新时间，精确到毫秒
     */
    @TableField(fill = FieldFill.UPDATE)
    @ApiModelProperty(hidden = true)
    private LocalDateTime updateTime;

    public Long getUpdateUser() {
        return updateUser;
    }

    public void setUpdateUser(Long updateUser) {
        this.updateUser = updateUser;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
