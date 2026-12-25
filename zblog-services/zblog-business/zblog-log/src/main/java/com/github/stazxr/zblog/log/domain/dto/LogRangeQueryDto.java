package com.github.stazxr.zblog.log.domain.dto;

/** 日志统计查询范围。 */
public class LogRangeQueryDto {
    /** 最近天数，仅允许1、7、30天 */
    private Integer days;

    /** @return 最近天数，仅允许1、7、30天 */
    public Integer getDays() {
        return days;
    }

    /** @param days 最近天数，仅允许1、7、30天 */
    public void setDays(Integer days) {
        this.days = days;
    }
}
