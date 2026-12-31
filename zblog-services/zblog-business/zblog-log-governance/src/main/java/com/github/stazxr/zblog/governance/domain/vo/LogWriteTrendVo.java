package com.github.stazxr.zblog.governance.domain.vo;

/** 写入趋势 */
public class LogWriteTrendVo {
    /** 统计时段 */
    private String period;

    /** 写入 */
    private Long written;

    /** 失败 */
    private Long failures;

    /** 丢弃 */
    private Long dropped;

    /** @return 统计时段 */
    public String getPeriod() {
        return period;
    }

    /** @param period 统计时段 */
    public void setPeriod(String period) {
        this.period = period;
    }

    /** @return 写入 */
    public Long getWritten() {
        return written;
    }

    /** @param written 写入 */
    public void setWritten(Long written) {
        this.written = written;
    }

    /** @return 失败 */
    public Long getFailures() {
        return failures;
    }

    /** @param failures 失败 */
    public void setFailures(Long failures) {
        this.failures = failures;
    }

    /** @return 丢弃 */
    public Long getDropped() {
        return dropped;
    }

    /** @param dropped 丢弃 */
    public void setDropped(Long dropped) {
        this.dropped = dropped;
    }
}
