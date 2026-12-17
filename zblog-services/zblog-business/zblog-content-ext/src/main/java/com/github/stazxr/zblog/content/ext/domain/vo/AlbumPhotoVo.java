package com.github.stazxr.zblog.content.ext.domain.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.NumberSerializer;
import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/** 相册照片 */
@Getter
@Setter
@ApiModel("相册照片")
public class AlbumPhotoVo extends BaseVo {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("编号")
    private Long id;

    @ApiModelProperty("图片名称")
    private String name;

    @ApiModelProperty("图片地址")
    private String url;

    @ApiModelProperty("回收站状态")
    private Boolean deleted;

    @ApiModelProperty("创建时间戳")
    @JsonSerialize(using = NumberSerializer.class)
    private Long created;
}
