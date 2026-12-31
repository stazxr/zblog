package com.github.stazxr.zblog.column.domain.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.core.base.BaseEntity;

/**
 * 专栏
 *
 * @author SunTao
 * @since 2026-12-16
 */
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSlug() {
        return slug;
    }

    public void setSlug(String slug) {
        this.slug = slug;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
