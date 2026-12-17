package com.github.stazxr.zblog.content.ext.domain.vo;

import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/** 上传结果 */
@Getter
@Setter
@ApiModel("上传结果")
public class ContentImageVo extends BaseVo {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("图片地址")
    private String url;
}
