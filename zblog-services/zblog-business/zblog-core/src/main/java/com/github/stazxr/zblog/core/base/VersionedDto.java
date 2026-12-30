package com.github.stazxr.zblog.core.base;

import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;

/**
 * 乐观锁DTO
 * <p>
 * 新增时由数据库生成初始版本，编辑时必须提交读取时的版本
 *
 * @author SunTao
 * @since 2026-12-30
 */
@ApiModel("乐观锁DTO")
public class VersionedDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    /**
     * 乐观锁版本号
     */
    @Null(groups = Create.class, message = "{LOCK_VERSION_FORBIDDEN}")
    @NotNull(groups = Update.class, message = "{LOCK_VERSION_REQUIRED}")
    @Min(value = 1, groups = Update.class, message = "{LOCK_VERSION_INVALID}")
    @ApiModelProperty("乐观锁版本号")
    private Integer version;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }
}
