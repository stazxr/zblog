package com.github.stazxr.zblog.file.api.model;

import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/** 上传结果 */
@ApiModel("上传结果")
public class ContentImageVo extends BaseVo {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("图片地址")
    private String url;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }
}
