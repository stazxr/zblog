package com.github.stazxr.zblog.visitor.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 访客日志查询参数
 *
 * @author SunTao
 * @since 2026-07-21
 */
@ApiModel("访客日志查询参数")
public class VisitorLogQueryDto extends PageParam {
    private static final long serialVersionUID = 1L;

    /**
     * 访客id
     */
    @ApiModelProperty("访客id")
    private String visitorId;

    /**
     * IP
     */
    @ApiModelProperty("IP")
    private String ip;

    public String getVisitorId() {
        return visitorId;
    }

    public void setVisitorId(String visitorId) {
        this.visitorId = visitorId;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }
}
