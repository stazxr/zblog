package com.github.stazxr.zblog.log.domain.dto;

/** 按已保存策略手动执行一批清理。 */
public class LogCleanupDto {
    /** 预览时的策略版本 */
    private Integer version;

    /** @return 预览时的策略版本 */
    public Integer getVersion() {
        return version;
    }

    /** @param version 预览时的策略版本 */
    public void setVersion(Integer version) {
        this.version = version;
    }
}
