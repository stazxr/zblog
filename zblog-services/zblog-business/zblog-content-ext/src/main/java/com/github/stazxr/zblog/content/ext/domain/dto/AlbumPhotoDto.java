package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/** 照片操作 */
@Getter
@Setter
@ApiModel("照片操作")
public class AlbumPhotoDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    @NotNull
    @ApiModelProperty("来源相册")
    private Long albumId;

    @NotBlank
    @ApiModelProperty("操作类型")
    private String action;

    @ApiModelProperty("目标相册")
    private Long targetId;

    @Valid
    @Size(max = 20)
    @ApiModelProperty("新增照片")
    private List<ContentImageDto> files;

    @ApiModelProperty("照片编号")
    private List<Long> ids;
}
