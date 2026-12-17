package com.github.stazxr.zblog.portal.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * 文章查询
 *
 * @author SunTao
 * @since 2026-11-20
 */
@Getter
@Setter
@ApiModel("文章查询参数")
public class PortalArticleQueryDto extends PageParam {
    private static final long serialVersionUID = 7924529791630919302L;

    /**
     * 作者id
     */
    @ApiModelProperty("作者id")
    private Long authorId;

    /**
     * 分类id
     */
    @ApiModelProperty("分类id")
    private Long categoryId;

    /**
     * 标签id
     */
    @ApiModelProperty("标签id")
    private Long tagId;

    private java.util.List<Long> featuredIds;
}
