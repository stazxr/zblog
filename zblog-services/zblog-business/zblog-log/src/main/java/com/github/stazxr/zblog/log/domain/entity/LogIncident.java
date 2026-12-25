package com.github.stazxr.zblog.log.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 异常处理状态。 */
@TableName("log_incident")
public class LogIncident implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 接口编码 */
    private String interfaceCode;

    /** 错误码，未提供时为空 */
    private String errorKey;

    /** 处理时最新日志 */
    private Long lastId;

    /** 处理状态 */
    private String state;

    /** 备注 */
    private String note;

    /** 处理人 */
    private String editor;

    /** 处理时间 */
    private java.time.LocalDateTime updated;

    /** @return 接口编码 */
    public String getInterfaceCode() {
        return interfaceCode;
    }

    /** @param interfaceCode 接口编码 */
    public void setInterfaceCode(String interfaceCode) {
        this.interfaceCode = interfaceCode;
    }

    /** @return 错误码，未提供时为空 */
    public String getErrorKey() {
        return errorKey;
    }

    /** @param errorKey 错误码，未提供时为空 */
    public void setErrorKey(String errorKey) {
        this.errorKey = errorKey;
    }

    /** @return 处理时最新日志 */
    public Long getLastId() {
        return lastId;
    }

    /** @param lastId 处理时最新日志 */
    public void setLastId(Long lastId) {
        this.lastId = lastId;
    }

    /** @return 处理状态 */
    public String getState() {
        return state;
    }

    /** @param state 处理状态 */
    public void setState(String state) {
        this.state = state;
    }

    /** @return 备注 */
    public String getNote() {
        return note;
    }

    /** @param note 备注 */
    public void setNote(String note) {
        this.note = note;
    }

    /** @return 处理人 */
    public String getEditor() {
        return editor;
    }

    /** @param editor 处理人 */
    public void setEditor(String editor) {
        this.editor = editor;
    }

    /** @return 处理时间 */
    public java.time.LocalDateTime getUpdated() {
        return updated;
    }

    /** @param updated 处理时间 */
    public void setUpdated(java.time.LocalDateTime updated) {
        this.updated = updated;
    }
}
