package com.github.stazxr.zblog.version.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.core.base.BaseEntity;

import java.time.LocalDateTime;

/**
 * 修订版本
 *
 * @author SunTao
 * @since 2022-10-14
 */
@TableName("version")
public class Version extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 版本id
     */
    @TableId
    private Long id;

    /**
     * 版本名称
     */
    private String versionName;

    /**
     * 修订内容
     */
    private String updateContent;

    /**
     * 发布时间
     */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDateTime publishedTime;

    /**
     * 版本排序
     */
    private Integer sort;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVersionName() {
        return versionName;
    }

    public void setVersionName(String versionName) {
        this.versionName = versionName;
    }

    public String getUpdateContent() {
        return updateContent;
    }

    public void setUpdateContent(String updateContent) {
        this.updateContent = updateContent;
    }

    public LocalDateTime getPublishedTime() {
        return publishedTime;
    }

    public void setPublishedTime(LocalDateTime publishedTime) {
        this.publishedTime = publishedTime;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }
}
