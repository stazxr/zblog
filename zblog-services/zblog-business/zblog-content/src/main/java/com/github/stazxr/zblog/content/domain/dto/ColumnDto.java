package com.github.stazxr.zblog.content.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.util.List;

/**
 * 专栏信息
 */
@Getter
@Setter
@ApiModel("专栏DTO")
public class ColumnDto extends BaseDto {
    private static final long serialVersionUID = -557439994690632137L;

    /**
     * 专栏id
     */
    @Null(groups = Create.class, message = "{TECH_PARAM_INVALID1}")
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("专栏id")
    private Long id;

    @Null(groups = Create.class, message = "{TECH_PARAM_INVALID1}")
    @NotNull(groups = Update.class, message = "{TECH_PARAM_MISS}")
    @Min(value = 1, groups = Update.class)
    @ApiModelProperty("编辑时传入查询专栏详情返回的版本号")
    private Integer version;

    /**
     * 专栏名称
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{COLUMN_NAME_REQUIRED}")
    @Size(max = 60, groups = {Create.class, Update.class})
    @ApiModelProperty("专栏名称")
    private String name;

    /**
     * 路径标识
     */
    @NotBlank(groups = {Create.class, Update.class}, message = "{COLUMN_SLUG_REQUIRED}")
    @Size(max = 100, groups = {Create.class, Update.class})
    @Pattern(regexp = "[a-z0-9]+(?:-[a-z0-9]+)*", groups = {Create.class, Update.class}, message = "COLUMN_SLUG_PATTERN_INVALID")
    @ApiModelProperty("路径标识")
    private String slug;

    /**
     * 专栏描述
     */
    @ApiModelProperty("专栏描述")
    private String description;

    /**
     * 专栏状态
     */
    @NotNull(groups = {Create.class, Update.class})
    @ApiModelProperty("是否启用")
    private Boolean enabled;

    /**
     * 专栏排序
     */
    @NotNull(groups = {Create.class, Update.class}, message = "{PARAM_SORT_REQUIRED}")
    @Min(value = 1, groups = {Create.class, Update.class}, message = "{PARAM_SORT_MIN1}")
    @Max(value = 99999, groups = {Create.class, Update.class}, message = "{PARAM_SORT_MAX99999}")
    @ApiModelProperty(value = "专栏排序", example = "99999")
    private Integer sort;

    /**
     * 专栏选文
     */
    @Valid
    @NotNull(groups = {Create.class, Update.class}, message = "{TECH_PARAM_MISS}")
    @ApiModelProperty("文章列表，按目录顺序提交")
    private List<ArticleColumnDto> articleList;
}
