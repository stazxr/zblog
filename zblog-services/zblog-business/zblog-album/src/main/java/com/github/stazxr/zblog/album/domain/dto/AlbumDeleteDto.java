package com.github.stazxr.zblog.album.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

/** 删除相册 */
@ApiModel("删除相册")
public class AlbumDeleteDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    @NotNull
    @ApiModelProperty("编号")
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
