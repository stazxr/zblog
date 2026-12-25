package com.github.stazxr.zblog.log.domain.dto;

/** 审计查询条件。 */
public class LogAuditQueryDto {
    /** 按请求流水号筛选 */
    private String traceId;

    /** 配置模块 */
    private String scope;

    /** @return 按请求流水号筛选 */
    public String getTraceId() {
        return traceId;
    }

    /** @param traceId 按请求流水号筛选 */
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
}
