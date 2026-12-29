package com.github.stazxr.zblog.content.domain.vo;

import com.github.stazxr.zblog.core.base.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 专栏详情
 */
@Getter
@Setter
@ApiModel("专栏VO")
public class ColumnVo extends BaseVo {
    private static final long serialVersionUID = -5857828430520686272L;

    /**
     * 专栏id
     */
    @ApiModelProperty("专栏id")
    private Long id;

    @ApiModelProperty("专栏版本号")
    private Integer version;

    /**
     * 专栏名称
     */
    @ApiModelProperty("专栏名称")
    private String name;

    /**
     * 路径标识
     */
    @ApiModelProperty("路径标识")
    private String slug;

    /**
     * 专栏描述
     */
    @ApiModelProperty("专栏描述")
    private String description;

    /**
     * 是否启用
     */
    @ApiModelProperty("是否启用")
    private Boolean enabled;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    private Integer sort;

    /**
     * 文章数
     */
    @ApiModelProperty("文章数")
    private Integer articleCount;

    /**
     * 专栏目录
     */
    @ApiModelProperty("专栏目录")
    private List<ArticleColumnVo> articleList;
}
