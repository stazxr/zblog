package com.github.stazxr.zblog.core.base;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

/**
 * 记录创建信息，普通更新不允许改写创建字段
 *
 * @param <T> 当前模型类型
 *
 * @author SunTao
 * @since 2026-12-30
 */
public abstract class BaseCreateEntity<T extends BaseCreateEntity<T>> extends Model<T> {
    private static final long serialVersionUID = 1L;

    /**
     * 创建用户编号
     */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    @ApiModelProperty(hidden = true)
    private Long createUser;

    /**
     * 创建时间，精确到毫秒
     */
    @TableField(fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NEVER)
    @ApiModelProperty(hidden = true)
    private LocalDateTime createTime;

    /**
     * 禁止通过 ActiveRecord 绕过 Mapper 的条件更新限制。
     *
     * @param updateWrapper 更新条件
     * @throws UnsupportedOperationException 使用通用条件更新时抛出
     */
    @Override
    public boolean update(Wrapper<T> updateWrapper) {
        throw new UnsupportedOperationException("禁止通用条件更新，请使用 updateById 或自定义更新语句");
    }

    public Long getCreateUser() {
        return createUser;
    }

    public void setCreateUser(Long createUser) {
        this.createUser = createUser;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
