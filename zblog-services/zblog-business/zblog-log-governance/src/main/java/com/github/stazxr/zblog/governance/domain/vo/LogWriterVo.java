package com.github.stazxr.zblog.governance.domain.vo;

/** 当前节点写入状态。 */
public class LogWriterVo {
    /** 待写入 */
    private Long pending;

    /** 写入失败 */
    private Long failed;

    /** 队列拒绝 */
    private Long rejected;

    /** 直接丢弃 */
    private Long dropped;

    /** 同步降级 */
    private Long fallback;

    /** @return 待写入 */
    public Long getPending() {
        return pending;
    }

    /** @param pending 待写入 */
    public void setPending(Long pending) {
        this.pending = pending;
    }

    /** @return 写入失败 */
    public Long getFailed() {
        return failed;
    }

    /** @param failed 写入失败 */
    public void setFailed(Long failed) {
        this.failed = failed;
    }

    /** @return 队列拒绝 */
    public Long getRejected() {
        return rejected;
    }

    /** @param rejected 队列拒绝 */
    public void setRejected(Long rejected) {
        this.rejected = rejected;
    }

    /** @return 直接丢弃 */
    public Long getDropped() {
        return dropped;
    }

    /** @param dropped 直接丢弃 */
    public void setDropped(Long dropped) {
        this.dropped = dropped;
    }

    /** @return 同步降级 */
    public Long getFallback() {
        return fallback;
    }

    /** @param fallback 同步降级 */
    public void setFallback(Long fallback) {
        this.fallback = fallback;
    }
}
