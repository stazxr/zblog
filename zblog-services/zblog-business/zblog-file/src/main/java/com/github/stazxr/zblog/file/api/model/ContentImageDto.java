package com.github.stazxr.zblog.file.api.model;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

/** 已上传图片 */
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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
