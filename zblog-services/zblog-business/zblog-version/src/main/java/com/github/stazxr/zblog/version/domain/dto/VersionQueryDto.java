package com.github.stazxr.zblog.version.domain.dto;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 修订版本查询参数
 *
 * @author SunTao
 * @since 2022-10-14
 */
@ApiModel("修订版本查询参数")
public class VersionQueryDto extends PageParam {
    private static final long serialVersionUID = -6088730149798424641L;

    /**
     * 版本名称
     */
    @ApiModelProperty("版本名称")
    private String versionName;

    /**
     * 版本描述
     */
    @ApiModelProperty(value = "版本描述", notes = "模糊查询")
    private String updateContent;

    /**
     * 是否公开，空表示全部
     */
    @ApiModelProperty("是否公开")
    private Boolean published;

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

    public Boolean getPublished() {
        return published;
    }

    public void setPublished(Boolean published) {
        this.published = published;
    }
}
