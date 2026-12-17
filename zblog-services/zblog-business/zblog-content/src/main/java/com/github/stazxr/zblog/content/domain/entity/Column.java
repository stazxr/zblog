package com.github.stazxr.zblog.content.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.core.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 专栏
 *
 * @author SunTao
 * @since 2026-12-16
 */
@Getter
@Setter
@TableName("`column`")
public class Column extends BaseEntity {
    private static final long serialVersionUID = 1772570282689724232L;

    /**
     * 专栏id
     */
    @TableId
    private Long id;

    /**
     * 专栏名称
     */
    @TableField(value = "`NAME`")
    private String name;

    /** 路径标识 */
    private String slug;

    /**
     * 专栏描述
     */
    private String description;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 是否启用
     */
    private Boolean enabled;
}
