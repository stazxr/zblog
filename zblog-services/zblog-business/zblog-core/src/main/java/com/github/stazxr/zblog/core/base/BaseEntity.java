package com.github.stazxr.zblog.core.base;

import com.baomidou.mybatisplus.annotation.Version;
import com.github.stazxr.zblog.core.util.ToStringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 基础实体，该类可以作为其他实体类的基类，提供通用字段
 *
 * @author SunTao
 * @since 2020-11-15
 */
@ApiModel("基础实体")
public abstract class BaseEntity extends BaseAuditEntity<BaseEntity> {
    private static final long serialVersionUID = 1L;

    /**
	 * 乐观锁版本号，用于处理并发修改
	 */
	@Version
	@ApiModelProperty(hidden = true)
	private Integer version;

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    @Override
	public String toString() {
		return ToStringUtils.buildString(this);
	}
}
