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

    /** 标题、摘要和正文的检索词。 */
    @ApiModelProperty("搜索关键词")
    private String keyword;

    /** 按自然月归档。 */
    @ApiModelProperty("归档月份（yyyy-MM）")
    private String month;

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

    /** 专栏编号。 */
    private Long columnId;

    /** 获取专栏编号。 */
    public Long getColumnId() {
        return columnId;
    }

    /** 设置专栏编号。 */
    public void setColumnId(Long columnId) {
        this.columnId = columnId;
    }

    /** 个人文章分组。 */
    private String shelf;

    /** 获取个人文章分组。 */
    public String getShelf() {
        return shelf;
    }

    /** 设置个人文章分组。 */
    public void setShelf(String shelf) {
        this.shelf = shelf;
    }
}
