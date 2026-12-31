package com.github.stazxr.zblog.governance.domain.dto;

import javax.validation.constraints.Min;

import javax.validation.constraints.NotNull;

/** 按已保存策略手动执行一批清理。 */
public class LogCleanupDto {
    /** 预览时的策略版本 */
    @NotNull(message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 1, message = "{LOCK_VERSION_INVALID}")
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
