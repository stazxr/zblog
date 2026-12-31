package com.github.stazxr.zblog.policy.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 系统配置表 */
@TableName("zb_setting")
public class ZbSetting implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 配置项唯一标识 */
    @com.baomidou.mybatisplus.annotation.TableId(value = "SETTING_KEY", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private String settingKey;

    /** 配置内容（JSON格式） */
    private String body;

    /** 配置版本号（乐观锁） */
    private Integer revision;

    /** 最后修改用户id */
    private Long editor;

    /** 配置更新时间 */
    private java.time.LocalDateTime updated;

    /** @return 配置项唯一标识 */
    public String getSettingKey() {
        return settingKey;
    }

    /** @param settingKey 配置项唯一标识 */
    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    /** @return 配置内容（JSON格式） */
    public String getBody() {
        return body;
    }

    /** @param body 配置内容（JSON格式） */
    public void setBody(String body) {
        this.body = body;
    }

    /** @return 配置版本号（乐观锁） */
    public Integer getRevision() {
        return revision;
    }

    /** @param revision 配置版本号（乐观锁） */
    public void setRevision(Integer revision) {
        this.revision = revision;
    }

    /** @return 最后修改用户id */
    public Long getEditor() {
        return editor;
    }

    /** @param editor 最后修改用户id */
    public void setEditor(Long editor) {
        this.editor = editor;
    }

    /** @return 配置更新时间 */
    public java.time.LocalDateTime getUpdated() {
        return updated;
    }

    /** @param updated 配置更新时间 */
    public void setUpdated(java.time.LocalDateTime updated) {
        this.updated = updated;
    }
}
