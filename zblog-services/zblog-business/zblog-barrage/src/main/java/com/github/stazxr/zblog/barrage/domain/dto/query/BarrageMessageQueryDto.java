package com.github.stazxr.zblog.barrage.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 弹幕查询参数
 *
 * @author SunTao
 * @since 2026-07-06
 */
@ApiModel("弹幕查询参数")
public class BarrageMessageQueryDto extends PageParam {
    private static final long serialVersionUID = 1L;

    /**
     * 弹幕内容
     */
    @ApiModelProperty("弹幕内容")
    private String content;

    /**
     * 用户昵称
     */
    @ApiModelProperty("用户昵称")
    private String nickname;

    /**
     * IP
     */
    @ApiModelProperty("IP")
    private String ip;

    /**
     * 审核状态
     */
    @ApiModelProperty("审核状态")
    private Integer auditStatus;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }
}
