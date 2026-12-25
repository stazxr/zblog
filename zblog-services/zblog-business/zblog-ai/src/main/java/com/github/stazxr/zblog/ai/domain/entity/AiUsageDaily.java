package com.github.stazxr.zblog.ai.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 小隅模型调用日统计表。 */
@TableName("ai_usage_daily")
public class AiUsageDaily implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 统计日期（按数据库日期） */
    @com.baomidou.mybatisplus.annotation.TableId(value = "STAT_DAY", type = com.baomidou.mybatisplus.annotation.IdType.INPUT)
    private java.time.LocalDate statDay;

    /** 模型请求总次数（含未完成请求） */
    private Long requests;

    /** 模型成功回答次数 */
    private Long successes;

    /** 游客发起的模型请求次数 */
    private Long guests;

    /** 模型已返回Token用量的请求次数 */
    private Long metered;

    /** 已计量的输入Token总数 */
    private Long inputTokens;

    /** 已计量的输出Token总数 */
    private Long outputTokens;

    /** @return 统计日期（按数据库日期） */
    public java.time.LocalDate getStatDay() {
        return statDay;
    }

    /** @param statDay 统计日期（按数据库日期） */
    public void setStatDay(java.time.LocalDate statDay) {
        this.statDay = statDay;
    }

    /** @return 模型请求总次数（含未完成请求） */
    public Long getRequests() {
        return requests;
    }

    /** @param requests 模型请求总次数（含未完成请求） */
    public void setRequests(Long requests) {
        this.requests = requests;
    }

    /** @return 模型成功回答次数 */
    public Long getSuccesses() {
        return successes;
    }

    /** @param successes 模型成功回答次数 */
    public void setSuccesses(Long successes) {
        this.successes = successes;
    }

    /** @return 游客发起的模型请求次数 */
    public Long getGuests() {
        return guests;
    }

    /** @param guests 游客发起的模型请求次数 */
    public void setGuests(Long guests) {
        this.guests = guests;
    }

    /** @return 模型已返回Token用量的请求次数 */
    public Long getMetered() {
        return metered;
    }

    /** @param metered 模型已返回Token用量的请求次数 */
    public void setMetered(Long metered) {
        this.metered = metered;
    }

    /** @return 已计量的输入Token总数 */
    public Long getInputTokens() {
        return inputTokens;
    }

    /** @param inputTokens 已计量的输入Token总数 */
    public void setInputTokens(Long inputTokens) {
        this.inputTokens = inputTokens;
    }

    /** @return 已计量的输出Token总数 */
    public Long getOutputTokens() {
        return outputTokens;
    }

    /** @param outputTokens 已计量的输出Token总数 */
    public void setOutputTokens(Long outputTokens) {
        this.outputTokens = outputTokens;
    }
}
