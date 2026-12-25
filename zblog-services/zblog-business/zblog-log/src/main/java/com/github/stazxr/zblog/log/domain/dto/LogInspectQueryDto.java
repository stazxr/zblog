package com.github.stazxr.zblog.log.domain.dto;

/** 日志检索条件 */
public class LogInspectQueryDto {
    /** 流水号 */
    private String trace;

    /** 关键词 */
    private String keyword;

    /** 开始日期 */
    private String start;

    /** 结束日期 */
    private String end;

    /** 页码 */
    private int page;

    /** 来源 */
    private String source;

    /** 文件名 */
    private String name;

    /** @return 流水号 */
    public String getTrace() {
        return trace;
    }

    /** @param trace 流水号 */
    public void setTrace(String trace) {
        this.trace = trace;
    }

    /** @return 关键词 */
    public String getKeyword() {
        return keyword;
    }

    /** @param keyword 关键词 */
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    /** @return 开始日期 */
    public String getStart() {
        return start;
    }

    /** @param start 开始日期 */
    public void setStart(String start) {
        this.start = start;
    }

    /** @return 结束日期 */
    public String getEnd() {
        return end;
    }

    /** @param end 结束日期 */
    public void setEnd(String end) {
        this.end = end;
    }

    /** @return 页码 */
    public int getPage() {
        return page;
    }

    /** @param page 页码 */
    public void setPage(int page) {
        this.page = page;
    }

    /** @return 来源 */
    public String getSource() {
        return source;
    }

    /** @param source 来源 */
    public void setSource(String source) {
        this.source = source;
    }

    /** @return 文件名 */
    public String getName() {
        return name;
    }

    /** @param name 文件名 */
    public void setName(String name) {
        this.name = name;
    }

    /** @return 当前页首条记录偏移量 */
    public long getOffset() {
        return 20L * Math.max(0L, (long) page - 1);
    }
}
