package com.github.stazxr.zblog.album.domain.dto;

import com.github.stazxr.zblog.file.api.model.ContentImageDto;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.*;

/** 照片操作 */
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

    public Long getAlbumId() {
        return albumId;
    }

    public void setAlbumId(Long albumId) {
        this.albumId = albumId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long targetId) {
        this.targetId = targetId;
    }

    public List<ContentImageDto> getFiles() {
        return files;
    }

    public void setFiles(List<ContentImageDto> files) {
        this.files = files;
    }

    public List<Long> getIds() {
        return ids;
    }

    public void setIds(List<Long> ids) {
        this.ids = ids;
    }
}
