package com.github.stazxr.zblog.log.domain.vo;

/** 当前节点的写入补偿统计 */
public class LogRetryVo {
    /** 待自动重试 */
    private long pending;

    /** 待人工重试 */
    private long manual;

    /** 启动以来补偿成功 */
    private long recovered;

    /** 启动以来文件异常 */
    private long errors;

    /** @return 待自动重试 */
    public long getPending() {
        return pending;
    }

    /** @param pending 待自动重试 */
    public void setPending(long pending) {
        this.pending = pending;
    }

    /** @return 待人工重试 */
    public long getManual() {
        return manual;
    }

    /** @param manual 待人工重试 */
    public void setManual(long manual) {
        this.manual = manual;
    }

    /** @return 启动以来补偿成功 */
    public long getRecovered() {
        return recovered;
    }

    /** @param recovered 启动以来补偿成功 */
    public void setRecovered(long recovered) {
        this.recovered = recovered;
    }

    /** @return 启动以来文件异常 */
    public long getErrors() {
        return errors;
    }

    /** @param errors 启动以来文件异常 */
    public void setErrors(long errors) {
        this.errors = errors;
    }

    /** 节点 */
    private String node;

    /** @return 节点 */
    public String getNode() {
        return node;
    }

    /** @param node 节点 */
    public void setNode(String node) {
        this.node = node;
    }

    /** 文件占用 */
    private long bytes;

    /** @return 文件占用 */
    public long getBytes() {
        return bytes;
    }

    /** @param bytes 文件占用 */
    public void setBytes(long bytes) {
        this.bytes = bytes;
    }

    /** 失败文件明细 */
    private java.util.List<LogFailedVo> details;

    /** @return 失败文件明细 */
    public java.util.List<LogFailedVo> getDetails() {
        return details;
    }

    /** @param details 失败文件明细 */
    public void setDetails(java.util.List<LogFailedVo> details) {
        this.details = details;
    }
}
