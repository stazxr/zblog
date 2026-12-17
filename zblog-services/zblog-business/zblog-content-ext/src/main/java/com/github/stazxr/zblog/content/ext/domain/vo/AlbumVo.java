package com.github.stazxr.zblog.content.ext.domain.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.NumberSerializer;
import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** 相册信息 */
@Getter
@Setter
@ApiModel("相册信息")
public class AlbumVo extends BaseVo {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("编号")
    private Long id;

    @ApiModelProperty("相册名称")
    private String name;

    @ApiModelProperty("简介")
    private String description;

    @ApiModelProperty("可见性")
    private String visibility;

    @ApiModelProperty("封面照片编号")
    private Long coverId;

    @ApiModelProperty("创建时间戳")
    @JsonSerialize(using = NumberSerializer.class)
    private Long created;

    @ApiModelProperty("修改时间戳")
    @JsonSerialize(using = NumberSerializer.class)
    private Long updated;

    @ApiModelProperty("照片")
    private List<AlbumPhotoVo> photos;
}
