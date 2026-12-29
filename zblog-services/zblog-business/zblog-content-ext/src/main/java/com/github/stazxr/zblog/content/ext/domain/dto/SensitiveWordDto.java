package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import com.github.stazxr.zblog.core.base.VersionedDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 敏感词DTO
 *
 * @author SunTao
 * @since 2026-07-23
 */
@ApiModel("敏感词DTO")
public class SensitiveWordDto extends VersionedDto {
    private static final long serialVersionUID = -5354240181727096000L;

    /**
     * 敏感词id
     */
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("敏感词id")
    private Long id;

    /**
     * 敏感词
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{SENSITIVE_WORD_REQUIRED}")
    @ApiModelProperty("敏感词")
    private String word;

    /**
     * 状态
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{SENSITIVE_WORD_STATUS_REQUIRED}")
    @ApiModelProperty("状态")
    private Integer status;

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
