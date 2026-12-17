package com.github.stazxr.zblog.content.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 专栏查询参数
 */
@Getter
@Setter
@ApiModel("专栏查询参数")
public class ColumnQueryDto extends PageParam {
    private static final long serialVersionUID = 5615041626348554556L;

    /**
     * 专栏名称
     */
    @ApiModelProperty("专栏名称")
    private String name;

    /**
     * 路径标识
     */
    @ApiModelProperty("路径标识")
    private String slug;

    /**
     * 是否启用
     */
    @ApiModelProperty("是否启用")
    private Boolean enabled;
}
