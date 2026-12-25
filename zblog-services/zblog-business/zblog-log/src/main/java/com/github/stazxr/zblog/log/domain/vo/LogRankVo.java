package com.github.stazxr.zblog.log.domain.vo;

/** 接口统计。 */
public class LogRankVo {
    /** 接口编码 */
    private String code;

    /** 操作名称 */
    private String title;

    /** 调用次数 */
    private Long calls;

    /** 平均耗时 */
    private Long avgMs;

    /** @return 接口编码 */
    public String getCode() {
        return code;
    }

    /** @param code 接口编码 */
    public void setCode(String code) {
        this.code = code;
    }

    /** @return 操作名称 */
    public String getTitle() {
        return title;
    }

    /** @param title 操作名称 */
    public void setTitle(String title) {
        this.title = title;
    }

    /** @return 调用次数 */
    public Long getCalls() {
        return calls;
    }

    /** @param calls 调用次数 */
    public void setCalls(Long calls) {
        this.calls = calls;
    }

    /** @return 平均耗时 */
    public Long getAvgMs() {
        return avgMs;
    }

    /** @param avgMs 平均耗时 */
    public void setAvgMs(Long avgMs) {
        this.avgMs = avgMs;
    }
}
