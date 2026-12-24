package com.github.stazxr.zblog.base.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 缓存查询参数
 *
 * @author SunTao
 * @since 2022-09-20
 */
@Getter
@Setter
@ApiModel("缓存查询参数")
public class CacheQueryDto extends PageParam {
    private static final long serialVersionUID = 6426537104354448710L;

    /**
     * 分类标识，* 表示其他缓存，留空查询全部分类
     */
    @ApiModelProperty("分类标识，* 表示其他缓存，留空查询全部分类")
    private String prefix = "";

    /**
     * 缓存键或查询关键字
     */
    @ApiModelProperty("缓存键或查询关键字")
    private String key = "";

    /**
     * 匹配方式，contains 包含、prefix 前缀、exact 精确
     */
    @ApiModelProperty("匹配方式，contains 包含、prefix 前缀、exact 精确")
    private String match = "contains";

    /**
     * 剩余有效期排序，ascending 升序、descending 降序，留空按缓存键排序
     */
    @ApiModelProperty("剩余有效期排序，ascending 升序、descending 降序，留空按缓存键排序")
    private String order = "";

    /**
     * 是否查询运行概览，默认不查询
     */
    @ApiModelProperty("是否查询运行概览，默认不查询")
    private Boolean overview;
}
