package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/** 已上传图片 */
@Getter
@Setter
@ApiModel("已上传图片")
public class ContentImageDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    @NotBlank
    @ApiModelProperty("图片地址")
    private String url;

    @NotBlank
    @Size(max = 255)
    @ApiModelProperty("图片名称")
    private String name;
}
