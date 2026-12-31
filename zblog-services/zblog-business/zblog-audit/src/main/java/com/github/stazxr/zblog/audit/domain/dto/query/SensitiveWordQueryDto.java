package com.github.stazxr.zblog.audit.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 敏感词查询参数
 *
 * @author SunTao
 * @since 2026-06-12
 */
@ApiModel("敏感词查询参数")
public class SensitiveWordQueryDto extends PageParam {
    private static final long serialVersionUID = -1214395791386269505L;

    /**
     * 敏感词
     */
    @ApiModelProperty("敏感词")
    private String word;

    /**
     * 敏感词状态
     */
    @ApiModelProperty("敏感词状态")
    private Integer status;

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
}
