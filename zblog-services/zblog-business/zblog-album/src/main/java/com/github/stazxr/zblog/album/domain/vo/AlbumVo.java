package com.github.stazxr.zblog.album.domain.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.NumberSerializer;
import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;

/** 相册信息 */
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    public Long getCoverId() {
        return coverId;
    }

    public void setCoverId(Long coverId) {
        this.coverId = coverId;
    }

    public Long getCreated() {
        return created;
    }

    public void setCreated(Long created) {
        this.created = created;
    }

    public Long getUpdated() {
        return updated;
    }

    public void setUpdated(Long updated) {
        this.updated = updated;
    }

    public List<AlbumPhotoVo> getPhotos() {
        return photos;
    }

    public void setPhotos(List<AlbumPhotoVo> photos) {
        this.photos = photos;
    }
}
