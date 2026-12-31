package com.github.stazxr.zblog.governance.domain.dto;

import javax.validation.constraints.Min;

import javax.validation.constraints.NotNull;

/** 日志策略保存参数，开关使用 0 和 1。 */
public class LogPolicyDto {
    /** 版本号 */
    @NotNull(message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 0, message = "{CONFIG_VERSION_INVALID}")
    private Integer version;

    /** 接口日志 */
    private Integer interfaces;

    /** 操作日志 */
    private Integer operations;

    /** 记录参数 */
    private Integer params;

    /** 记录返回值 */
    private Integer results;

    /** 记录堆栈 */
    private Integer stack;

    /** 成功请求采样百分比 */
    private Integer sample;

    /** 慢接口阈值（毫秒） */
    private Integer slow;

    /** 参数长度 */
    private Integer paramLimit;

    /** 返回值长度 */
    private Integer resultLimit;

    /** 堆栈长度 */
    private Integer stackLimit;

    /** 普通日志保留天数 */
    private Integer normalDays;

    /** 异常保留天数 */
    private Integer errorDays;

    /** 慢请求保留天数 */
    private Integer slowDays;

    /** 登录保留天数 */
    private Integer loginDays;

    /** 操作保留天数 */
    private Integer auditDays;

    /** 维护分区 */
    private Integer partition;

    /** 自动清理 */
    private Integer clean;

    /** @return 版本号 */
    public Integer getVersion() {
        return version;
    }

    /** @param version 版本号 */
    public void setVersion(Integer version) {
        this.version = version;
    }

    /** @return 接口日志 */
    public Integer getInterfaces() {
        return interfaces;
    }

    /** @param interfaces 接口日志 */
    public void setInterfaces(Integer interfaces) {
        this.interfaces = interfaces;
    }

    /** @return 操作日志 */
    public Integer getOperations() {
        return operations;
    }

    /** @param operations 操作日志 */
    public void setOperations(Integer operations) {
        this.operations = operations;
    }

    /** @return 记录参数 */
    public Integer getParams() {
        return params;
    }

    /** @param params 记录参数 */
    public void setParams(Integer params) {
        this.params = params;
    }

    /** @return 记录返回值 */
    public Integer getResults() {
        return results;
    }

    /** @param results 记录返回值 */
    public void setResults(Integer results) {
        this.results = results;
    }

    /** @return 记录堆栈 */
    public Integer getStack() {
        return stack;
    }

    /** @param stack 记录堆栈 */
    public void setStack(Integer stack) {
        this.stack = stack;
    }

    /** @return 成功请求采样百分比 */
    public Integer getSample() {
        return sample;
    }

    /** @param sample 成功请求采样百分比 */
    public void setSample(Integer sample) {
        this.sample = sample;
    }

    /** @return 慢接口阈值（毫秒） */
    public Integer getSlow() {
        return slow;
    }

    /** @param slow 慢接口阈值（毫秒） */
    public void setSlow(Integer slow) {
        this.slow = slow;
    }

    /** @return 参数长度 */
    public Integer getParamLimit() {
        return paramLimit;
    }

    /** @param paramLimit 参数长度 */
    public void setParamLimit(Integer paramLimit) {
        this.paramLimit = paramLimit;
    }

    /** @return 返回值长度 */
    public Integer getResultLimit() {
        return resultLimit;
    }

    /** @param resultLimit 返回值长度 */
    public void setResultLimit(Integer resultLimit) {
        this.resultLimit = resultLimit;
    }

    /** @return 堆栈长度 */
    public Integer getStackLimit() {
        return stackLimit;
    }

    /** @param stackLimit 堆栈长度 */
    public void setStackLimit(Integer stackLimit) {
        this.stackLimit = stackLimit;
    }

    /** @return 普通日志保留天数 */
    public Integer getNormalDays() {
        return normalDays;
    }

    /** @param normalDays 普通日志保留天数 */
    public void setNormalDays(Integer normalDays) {
        this.normalDays = normalDays;
    }

    /** @return 异常保留天数 */
    public Integer getErrorDays() {
        return errorDays;
    }

    /** @param errorDays 异常保留天数 */
    public void setErrorDays(Integer errorDays) {
        this.errorDays = errorDays;
    }

    /** @return 慢请求保留天数 */
    public Integer getSlowDays() {
        return slowDays;
    }

    /** @param slowDays 慢请求保留天数 */
    public void setSlowDays(Integer slowDays) {
        this.slowDays = slowDays;
    }

    /** @return 登录保留天数 */
    public Integer getLoginDays() {
        return loginDays;
    }

    /** @param loginDays 登录保留天数 */
    public void setLoginDays(Integer loginDays) {
        this.loginDays = loginDays;
    }

    /** @return 操作保留天数 */
    public Integer getAuditDays() {
        return auditDays;
    }

    /** @param auditDays 操作保留天数 */
    public void setAuditDays(Integer auditDays) {
        this.auditDays = auditDays;
    }

    /** @return 维护分区 */
    public Integer getPartition() {
        return partition;
    }

    /** @param partition 维护分区 */
    public void setPartition(Integer partition) {
        this.partition = partition;
    }

    /** @return 自动清理 */
    public Integer getClean() {
        return clean;
    }

    /** @param clean 自动清理 */
    public void setClean(Integer clean) {
        this.clean = clean;
    }

    /** 到期清理前是否归档 */
    private Integer archive;

    /** @return 归档开关 */
    public Integer getArchive() {
        return archive;
    }

    /** @param archive 归档开关 */
    public void setArchive(Integer archive) {
        this.archive = archive;
    }

    /** 记录 SQL 性能 */
    private Integer sqlEnabled;

    /** @return 记录 SQL 性能 */
    public Integer getSqlEnabled() {
        return sqlEnabled;
    }

    /** @param sqlEnabled 记录 SQL 性能 */
    public void setSqlEnabled(Integer sqlEnabled) {
        this.sqlEnabled = sqlEnabled;
    }

    /** 慢 SQL 阈值（毫秒） */
    private Integer sqlSlow;

    /** @return 慢 SQL 阈值（毫秒） */
    public Integer getSqlSlow() {
        return sqlSlow;
    }

    /** @param sqlSlow 慢 SQL 阈值（毫秒） */
    public void setSqlSlow(Integer sqlSlow) {
        this.sqlSlow = sqlSlow;
    }

    /** 归档文件保留天数（0 永久） */
    private Integer fileDays;

    /** @return 归档文件保留天数（0 永久） */
    public Integer getFileDays() {
        return fileDays;
    }

    /** @param fileDays 归档文件保留天数（0 永久） */
    public void setFileDays(Integer fileDays) {
        this.fileDays = fileDays;
    }

    /** 补偿容量上限（MB） */
    private Integer retryMiB;

    /** @return 补偿容量上限（MB） */
    public Integer getRetryMiB() {
        return retryMiB;
    }

    /** @param retryMiB 补偿容量上限（MB） */
    public void setRetryMiB(Integer retryMiB) {
        this.retryMiB = retryMiB;
    }

    /** 最低剩余空间（MB） */
    private Integer reserveMiB;

    /** @return 最低剩余空间（MB） */
    public Integer getReserveMiB() {
        return reserveMiB;
    }

    /** @param reserveMiB 最低剩余空间（MB） */
    public void setReserveMiB(Integer reserveMiB) {
        this.reserveMiB = reserveMiB;
    }

    /** 监控及告警保留天数 */
    private Integer metricDays;

    /** @return 监控及告警保留天数 */
    public Integer getMetricDays() {
        return metricDays;
    }

    /** @param metricDays 监控及告警保留天数 */
    public void setMetricDays(Integer metricDays) {
        this.metricDays = metricDays;
    }
}
