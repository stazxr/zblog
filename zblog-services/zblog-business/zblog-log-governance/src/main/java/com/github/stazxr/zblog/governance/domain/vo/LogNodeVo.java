package com.github.stazxr.zblog.governance.domain.vo;

/** 节点快照 */
public class LogNodeVo {
    /** 心跳 */
    private String time;

    /** 节点 */
    private String node;

    /** 指标 */
    private String metrics;

    /** 心跳间隔 */
    private Long ageSeconds;

    /** @return 心跳 */
    public String getTime() {
        return time;
    }

    /** @param time 心跳 */
    public void setTime(String time) {
        this.time = time;
    }

    /** @return 节点 */
    public String getNode() {
        return node;
    }

    /** @param node 节点 */
    public void setNode(String node) {
        this.node = node;
    }

    /** @return 指标 */
    public String getMetrics() {
        return metrics;
    }

    /** @param metrics 指标 */
    public void setMetrics(String metrics) {
        this.metrics = metrics;
    }

    /** @return 心跳间隔 */
    public Long getAgeSeconds() {
        return ageSeconds;
    }

    /** @param ageSeconds 心跳间隔 */
    public void setAgeSeconds(Long ageSeconds) {
        this.ageSeconds = ageSeconds;
    }
}
