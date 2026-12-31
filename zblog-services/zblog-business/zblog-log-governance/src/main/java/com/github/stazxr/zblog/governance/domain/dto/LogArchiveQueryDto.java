package com.github.stazxr.zblog.governance.domain.dto;

/** 日志归档操作 */
public class LogArchiveQueryDto {
    /** 文件名 */
    private String name;

    /** @return 文件名 */
    public String getName() {
        return name;
    }

    /** @param name 文件名 */
    public void setName(String name) {
        this.name = name;
    }
}
