package com.github.stazxr.zblog.governance.domain.vo;

/** 日志运维分页结果 */
public class LogInspectVo<T> {
    /** 当前页 */
    private java.util.List<T> rows;

    /** 匹配数量 */
    private long total;

    /** @return 当前页 */
    public java.util.List<T> getRows() {
        return rows;
    }

    /** @param rows 当前页 */
    public void setRows(java.util.List<T> rows) {
        this.rows = rows;
    }

    /** @return 匹配数量 */
    public long getTotal() {
        return total;
    }

    /** @param total 匹配数量 */
    public void setTotal(long total) {
        this.total = total;
    }

    /** 最近 24 小时写入趋势 */
    private java.util.List<LogWriteTrendVo> trend;

    /** @return 最近 24 小时写入趋势 */
    public java.util.List<LogWriteTrendVo> getTrend() {
        return trend;
    }

    /** @param trend 最近 24 小时写入趋势 */
    public void setTrend(java.util.List<LogWriteTrendVo> trend) {
        this.trend = trend;
    }
}
