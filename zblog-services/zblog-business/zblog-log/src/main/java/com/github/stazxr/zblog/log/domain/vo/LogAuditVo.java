package com.github.stazxr.zblog.log.domain.vo;

/** 配置变更记录。 */
public class LogAuditVo {
    /** 流水号 */
    private String traceId;

    /** 配置模块 */
    private String scope;

    /** 操作人 */
    private String operator;

    /** 字段名称 */
    private String fieldName;

    /** 修改前 */
    private String oldValue;

    /** 修改后 */
    private String newValue;

    /** 变更时间 */
    private String created;

    /** @return 流水号 */
    public String getTraceId() {
        return traceId;
    }

    /** @param traceId 流水号 */
    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    /** @return 配置模块 */
    public String getScope() {
        return scope;
    }

    /** @param scope 配置模块 */
    public void setScope(String scope) {
        this.scope = scope;
    }

    /** @return 操作人 */
    public String getOperator() {
        return operator;
    }

    /** @param operator 操作人 */
    public void setOperator(String operator) {
        this.operator = operator;
    }

    /** @return 字段名称 */
    public String getFieldName() {
        return fieldName;
    }

    /** @param fieldName 字段名称 */
    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    /** @return 修改前 */
    public String getOldValue() {
        return oldValue;
    }

    /** @param oldValue 修改前 */
    public void setOldValue(String oldValue) {
        this.oldValue = oldValue;
    }

    /** @return 修改后 */
    public String getNewValue() {
        return newValue;
    }

    /** @param newValue 修改后 */
    public void setNewValue(String newValue) {
        this.newValue = newValue;
    }

    /** @return 变更时间 */
    public String getCreated() {
        return created;
    }

    /** @param created 变更时间 */
    public void setCreated(String created) {
        this.created = created;
    }

    /** 业务对象编号 */
    private String businessId;

    /** @return 业务对象编号 */
    public String getBusinessId() {
        return businessId;
    }

    /** @param businessId 业务对象编号 */
    public void setBusinessId(String businessId) {
        this.businessId = businessId;
    }

    /** 操作名称 */
    private String actionName;

    /** @return 操作名称 */
    public String getActionName() {
        return actionName;
    }

    /** @param actionName 操作名称 */
    public void setActionName(String actionName) {
        this.actionName = actionName;
    }
}
