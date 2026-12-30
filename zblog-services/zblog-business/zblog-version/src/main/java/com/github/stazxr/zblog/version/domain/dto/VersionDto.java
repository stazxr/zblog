package com.github.stazxr.zblog.version.domain.dto;

import com.github.stazxr.zblog.core.base.VersionedDto;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.*;

/**
 * 版本DTO
 *
 * @author SunTao
 * @since 2022-10-14
 */
@ApiModel("版本DTO")
public class VersionDto extends VersionedDto {
    private static final long serialVersionUID = 1L;

    /**
     * 版本id
     */
    @Null(groups = Create.class, message = "{TECH_PARAM_INVALID1}")
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("版本id")
    private Long id;

    /**
     * 版本名称
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{VERSION_NAME_REQUIRED}")
    @Size(max = 30, groups = {Create.class, Update.class})
    @ApiModelProperty("版本名称")
    private String versionName;

    /**
     * 版本描述
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{VERSION_UPDATE_CONTENT_REQUIRED}")
    @ApiModelProperty("版本描述")
    @Size(max = 2000, groups = {Create.class, Update.class})
    private String updateContent;

    /**
     * 版本排序
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{PARAM_SORT_REQUIRED}")
    @Min(value = 1, groups = {Create.class, Update.class}, message = "{PARAM_SORT_MIN1}")
    @Max(value = 99999, groups = {Create.class, Update.class}, message = "{PARAM_SORT_MAX99999}")
    @ApiModelProperty("版本排序")
    private Integer sort;

    /**
     * 是否在门户公开更新说明
     */
    @NotNull(groups = {Create.class, Update.class})
    private Boolean published;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVersionName() {
        return versionName;
    }

    public void setVersionName(String versionName) {
        this.versionName = versionName;
    }

    public String getUpdateContent() {
        return updateContent;
    }

    public void setUpdateContent(String updateContent) {
        this.updateContent = updateContent;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }

    public Boolean getPublished() {
        return published;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }
}
