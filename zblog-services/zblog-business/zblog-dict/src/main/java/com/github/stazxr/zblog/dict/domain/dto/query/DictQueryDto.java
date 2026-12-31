package com.github.stazxr.zblog.dict.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 字典查询参数
 *
 * @author SunTao
 * @since 2022-09-20
 */
@ApiModel("字典查询参数")
public class DictQueryDto extends PageParam {
    private static final long serialVersionUID = -8231077447608203396L;

    /**
     * 字典名称
     */
    @ApiModelProperty(value = "字典名称", notes = "模糊查询")
    private String dictName;

    public String getDictName() {
        return dictName;
    }

    public void setDictName(String dictName) {
        this.dictName = dictName;
    }
}
