package com.github.stazxr.zblog.site.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 网站链接查询参数
 *
 * @author SunTao
 * @since 2026-08-23
 */
@ApiModel("网站链接查询参数")
public class WebsiteLinkQueryDto extends PageParam {
    private static final long serialVersionUID = 1L;

    /**
     * 链接名称
     */
    @ApiModelProperty("链接名称")
    private String linkName;

    /**
     * 链接类型
     */
    @ApiModelProperty("链接类型")
    private String linkType;

    /**
     * 是否启用
     */
    @ApiModelProperty("是否启用")
    private Boolean enabled;

    public String getLinkName() {
        return linkName;
    }

    public void setLinkName(String linkName) {
        this.linkName = linkName;
    }

    public String getLinkType() {
        return linkType;
    }

    public void setLinkType(String linkType) {
        this.linkType = linkType;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
