package com.github.stazxr.zblog.version.domain.vo;

import com.github.stazxr.zblog.core.base.VersionedVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

/**
 * 版本VO
 *
 * @author SunTao
 * @since 2022-10-14
 */
@ApiModel("版本VO")
public class VersionVo extends VersionedVo {
    private static final long serialVersionUID = 1L;

    /**
     * 版本id
     */
    @ApiModelProperty("版本id")
    private Long id;

    /**
     * 版本名称
     */
    @ApiModelProperty("版本名称")
    private String versionName;

    /**
     * 版本描述
     */
    @ApiModelProperty("版本描述")
    private String updateContent;

    /**
     * 发布时间，草稿为空
     */
    @ApiModelProperty("发布时间")
    private LocalDateTime publishedTime;

    /**
     * 版本排序
     */
    @ApiModelProperty("版本排序")
    private Integer sort;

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

    public LocalDateTime getPublishedTime() {
        return publishedTime;
    }

    public void setPublishedTime(LocalDateTime publishedTime) {
        this.publishedTime = publishedTime;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
    }
}
