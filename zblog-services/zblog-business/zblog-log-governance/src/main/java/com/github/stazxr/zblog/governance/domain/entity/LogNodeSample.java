package com.github.stazxr.zblog.governance.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 日志写入节点分钟趋势。 */
@TableName("log_node_sample")
public class LogNodeSample implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 节点名 */
    private String nodeId;

    /** 采集时间 */
    private java.time.LocalDateTime bucket;

    /** 本周期初次写入成功量 */
    private Long written;

    /** 本周期初次写入失败量 */
    private Long failures;

    /** 本周期丢弃量 */
    private Long dropped;

    /** @return 节点名 */
    public String getNodeId() {
        return nodeId;
    }

    /** @param nodeId 节点名 */
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    /** @return 采集时间 */
    public java.time.LocalDateTime getBucket() {
        return bucket;
    }

    /** @param bucket 采集时间 */
    public void setBucket(java.time.LocalDateTime bucket) {
        this.bucket = bucket;
    }

    /** @return 本周期初次写入成功量 */
    public Long getWritten() {
        return written;
    }

    /** @param written 本周期初次写入成功量 */
    public void setWritten(Long written) {
        this.written = written;
    }

    /** @return 本周期初次写入失败量 */
    public Long getFailures() {
        return failures;
    }

    /** @param failures 本周期初次写入失败量 */
    public void setFailures(Long failures) {
        this.failures = failures;
    }

    /** @return 本周期丢弃量 */
    public Long getDropped() {
        return dropped;
    }

    /** @param dropped 本周期丢弃量 */
    public void setDropped(Long dropped) {
        this.dropped = dropped;
    }
}
