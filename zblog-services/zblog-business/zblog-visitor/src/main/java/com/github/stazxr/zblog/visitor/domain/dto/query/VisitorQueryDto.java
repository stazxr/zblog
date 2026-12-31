package com.github.stazxr.zblog.visitor.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDate;

/**
 * 访客查询参数
 *
 * @author SunTao
 * @since 2026-07-21
 */
@ApiModel("访客查询参数")
public class VisitorQueryDto extends PageParam {
    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    @ApiModelProperty("用户名")
    private String username;

    /**
     * IP
     */
    @ApiModelProperty("IP")
    private String ip;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }
}
