package com.github.stazxr.zblog.album.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.*;

/** 相册信息 */
@ApiModel("相册信息")
public class AlbumDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    @Null(groups = Create.class)
    @NotNull(groups = Update.class)
    @ApiModelProperty("编号")
    private Long id;

    @NotNull(groups = Update.class)
    @ApiModelProperty("修改时间戳")
    private Long updated;

    @NotNull(groups = {Create.class, Update.class})
    @Pattern(regexp = "公开|私密", groups = {Create.class, Update.class})
    @ApiModelProperty("可见性")
    private String visibility;

    @NotBlank(groups = {Create.class, Update.class})
    @Size(max = 60, groups = {Create.class, Update.class})
    @ApiModelProperty("相册名称")
    private String name;

    @Size(max = 300, groups = {Create.class, Update.class})
    @ApiModelProperty("简介")
    private String description;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUpdated() {
        return updated;
    }

    public void setUpdated(Long updated) {
        this.updated = updated;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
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
}
