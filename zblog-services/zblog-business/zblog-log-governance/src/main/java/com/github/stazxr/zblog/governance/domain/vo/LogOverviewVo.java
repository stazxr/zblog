package com.github.stazxr.zblog.governance.domain.vo;

import com.github.stazxr.zblog.log.domain.vo.LogFailureVo;

import com.github.stazxr.zblog.log.domain.vo.LogRankVo;

import com.github.stazxr.zblog.log.domain.vo.LogSummaryVo;

import com.github.stazxr.zblog.log.domain.vo.LogTrendVo;

import java.util.List;

/** 日志概览。 */
public class LogOverviewVo {
    /** 统计摘要 */
    private LogSummaryVo summary;

    /** 分时趋势 */
    private List<LogTrendVo> trend;

    /** 高频接口 */
    private List<LogRankVo> popular;

    /** 慢接口 */
    private List<LogRankVo> slow;

    /** 最近异常 */
    private List<LogFailureVo> recent;

    /** @return 统计摘要 */
    public LogSummaryVo getSummary() {
        return summary;
    }

    /** @param summary 统计摘要 */
    public void setSummary(LogSummaryVo summary) {
        this.summary = summary;
    }

    /** @return 分时趋势 */
    public List<LogTrendVo> getTrend() {
        return trend;
    }

    /** @param trend 分时趋势 */
    public void setTrend(List<LogTrendVo> trend) {
        this.trend = trend;
    }

    /** @return 高频接口 */
    public List<LogRankVo> getPopular() {
        return popular;
    }

    /** @param popular 高频接口 */
    public void setPopular(List<LogRankVo> popular) {
        this.popular = popular;
    }

    /** @return 慢接口 */
    public List<LogRankVo> getSlow() {
        return slow;
    }

    /** @param slow 慢接口 */
    public void setSlow(List<LogRankVo> slow) {
        this.slow = slow;
    }

    /** @return 最近异常 */
    public List<LogFailureVo> getRecent() {
        return recent;
    }

    /** @param recent 最近异常 */
    public void setRecent(List<LogFailureVo> recent) {
        this.recent = recent;
    }
}
