package com.github.stazxr.zblog.base.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 版本查询参数
 *
 * @author SunTao
 * @since 2022-10-14
 */
@Getter
@Setter
@ApiModel("版本查询参数")
public class VersionQueryDto extends PageParam {
    private static final long serialVersionUID = -6088730149798424641L;

    /**
     * 版本名称
     */
    @ApiModelProperty(value = "版本名称", notes = "模糊查询")
    private String versionName;

    /**
     * 版本描述
     */
    @ApiModelProperty(value = "版本描述", notes = "模糊查询")
    private String updateContent;

    /** 是否公开，空表示全部。 */
    private Boolean published;
}
