package com.github.stazxr.zblog.portal.domain.vo;

import java.time.LocalDateTime;

/** 门户公开的版本说明，不包含操作人、内部编号和乐观锁信息。 */
public class ReleaseVo {
    private String versionName;
    private String updateContent;
    private LocalDateTime publishedAt;

    /** 获取版本名称。 */
    public String getVersionName() {
        return versionName;
    }

    /** 设置版本名称。 */
    public void setVersionName(String versionName) {
        this.versionName = versionName;
    }

    /** 获取更新说明。 */
    public String getUpdateContent() {
        return updateContent;
    }

    /** 设置更新说明。 */
    public void setUpdateContent(String updateContent) {
        this.updateContent = updateContent;
    }

    /** 获取发布时间。 */
    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    /** 设置发布时间。 */
    public void setPublishedAt(LocalDateTime publishedAt) {
        this.publishedAt = publishedAt;
    }
}
