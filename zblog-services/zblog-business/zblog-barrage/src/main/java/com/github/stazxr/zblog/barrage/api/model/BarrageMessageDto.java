package com.github.stazxr.zblog.barrage.api.model;

import com.github.stazxr.zblog.core.base.BaseDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 弹幕信息
 *
 * @author SunTao
 * @since 2026-07-07
 */
@ApiModel("弹幕DTO")
public class BarrageMessageDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    /**
     * 弹幕内容
     */
    @NotBlank(message = "{PORTAL_BARRAGE_MESSAGE_CONTENT_REQUIRED}")
    @ApiModelProperty("弹幕内容")
    @Size(max = 200, message = "{TECH_PARAM_INVALID1}")
    private String content;

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
