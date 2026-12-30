package com.github.stazxr.zblog.core.base.impl;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.github.stazxr.zblog.core.base.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 带扩展字段的基础实体
 * <p>
 * 该类可以用于需要额外字段的场景，提供了扩展字段的灵活管理
 *
 * @author SunTao
 * @since 2022-06-23
 */
@ApiModel("带扩展字段的基础实体")
public class BaseEntityWithExtend extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /**
     * 扩展字段，存储 JSON 字符串
     */
    @TableField(typeHandler = FastjsonTypeHandler.class)
    @ApiModelProperty("扩展字段")
    private String extensionsJson;

    public String getExtensionsJson() {
        return extensionsJson;
    }

    public void setExtensionsJson(String extensionsJson) {
        this.extensionsJson = extensionsJson;
    }
}
