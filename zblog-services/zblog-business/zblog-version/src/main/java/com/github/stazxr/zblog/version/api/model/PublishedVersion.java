package com.github.stazxr.zblog.version.api.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 可供门户展示的已发布版本
 *
 * @author SunTao
 * @since 2026-12-31
 */
public class PublishedVersion implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 版本名称
     */
    private String versionName;

    /**
     * 版本更新说明
     */
    private String updateContent;

    /**
     * 发布时间
     */
    private LocalDateTime publishedTime;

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
}
