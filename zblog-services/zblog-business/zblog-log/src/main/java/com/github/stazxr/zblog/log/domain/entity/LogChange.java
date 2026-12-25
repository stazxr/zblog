package com.github.stazxr.zblog.log.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 业务变更审计。 */
@TableName("log_change")
public class LogChange implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 变更编号 */
    @com.baomidou.mybatisplus.annotation.TableId(value = "ID", type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Long id;

    /** 请求流水号 */
    private String traceId;

    /** 配置模块 */
    private String module;

    /** 操作人 */
    private String editor;

    /** 操作名称 */
    private String actionName;

    /** 业务对象编号 */
    private Long businessId;

    /** 变更字段 */
    private String fieldName;

    /** 原值 */
    private String beforeValue;

    /** 新值 */
    private String afterValue;

    /** 变更时间 */
    private java.time.LocalDateTime created;

    /** @return 变更编号 */
    public Long getId() {
        return id;
    }

    /** @param id 变更编号 */
    public void setId(Long id) {
        this.id = id;
    }

    /** @return 请求流水号 */
    public String getTraceId() {
        return traceId;
    }

    /** @param traceId 请求流水号 */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /** @return 配置模块 */
    public String getModule() {
        return module;
    }

    /** @param module 配置模块 */
    public void setModule(String module) {
        this.module = module;
    }

    /** @return 操作人 */
    public String getEditor() {
        return editor;
    }

    /** @param editor 操作人 */
    public void setEditor(String editor) {
        this.editor = editor;
    }

    /** @return 操作名称 */
    public String getActionName() {
        return actionName;
    }

    /** @param actionName 操作名称 */
    public void setActionName(String actionName) {
        this.actionName = actionName;
    }

    /** @return 业务对象编号 */
    public Long getBusinessId() {
        return businessId;
    }

    /** @param businessId 业务对象编号 */
    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    /** @return 变更字段 */
    public String getFieldName() {
        return fieldName;
    }

    /** @param fieldName 变更字段 */
    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    /** @return 原值 */
    public String getBeforeValue() {
        return beforeValue;
    }

    /** @param beforeValue 原值 */
    public void setBeforeValue(String beforeValue) {
        this.beforeValue = beforeValue;
    }

    /** @return 新值 */
    public String getAfterValue() {
        return afterValue;
    }

    /** @param afterValue 新值 */
    public void setAfterValue(String afterValue) {
        this.afterValue = afterValue;
    }

    /** @return 变更时间 */
    public java.time.LocalDateTime getCreated() {
        return created;
    }

    /** @param created 变更时间 */
    public void setCreated(java.time.LocalDateTime created) {
        this.created = created;
    }
}
