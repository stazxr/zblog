package com.github.stazxr.zblog.core.base;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 乐观锁VO
 *
 * @author SunTao
 * @since 2026-12-30
 */
@ApiModel("乐观锁VO")
public class VersionedVo extends BaseVo {
    private static final long serialVersionUID = 1L;

    /**
     * 乐观锁版本号
     */
    @ApiModelProperty("乐观锁版本号")
    private Integer version;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
