package com.github.stazxr.zblog.governance.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 日志节点健康快照。 */
@TableName("log_node")
public class LogNode implements Serializable {
    private static final long serialVersionUID = 1L;

    /** NODE_ID */
    @com.baomidou.mybatisplus.annotation.TableId(value = "NODE_ID", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private String nodeId;

    /** HEARTBEAT */
    private java.time.LocalDateTime heartbeat;

    /** METRICS */
    private String metrics;

    /** @return NODE_ID */
    public String getNodeId() {
        return nodeId;
    }

    /** @param nodeId NODE_ID */
    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    /** @return HEARTBEAT */
    public java.time.LocalDateTime getHeartbeat() {
        return heartbeat;
    }

    /** @param heartbeat HEARTBEAT */
    public void setHeartbeat(java.time.LocalDateTime heartbeat) {
        this.heartbeat = heartbeat;
    }

    /** @return METRICS */
    public String getMetrics() {
        return metrics;
    }

    /** @param metrics METRICS */
    public void setMetrics(String metrics) {
        this.metrics = metrics;
    }
}
