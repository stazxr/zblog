package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/** 删除相册 */
@Getter
@Setter
@ApiModel("删除相册")
public class AlbumDeleteDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    @NotNull
    @ApiModelProperty("编号")
    private Long id;
}
