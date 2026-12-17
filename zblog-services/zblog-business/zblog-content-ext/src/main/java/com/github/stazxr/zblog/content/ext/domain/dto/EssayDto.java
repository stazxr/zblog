package com.github.stazxr.zblog.content.ext.domain.dto;

import com.github.stazxr.zblog.core.base.BaseDto;
import com.github.stazxr.zblog.foundation.validation.group.Create;
import com.github.stazxr.zblog.foundation.validation.group.Update;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

/** 随笔信息 */
@Getter
@Setter
@ApiModel("随笔信息")
public class EssayDto extends BaseDto {
    private static final long serialVersionUID = 1L;

    @Null(groups = Create.class)
    @NotNull(groups = Update.class)
    @ApiModelProperty("编号")
    private Long id;

    @NotNull(groups = Update.class)
    @ApiModelProperty("修改时间戳")
    private Long updated;

    @NotNull(groups = {Create.class, Update.class})
    @Pattern(regexp = "公开|私密|草稿", groups = {Create.class, Update.class})
    @ApiModelProperty("可见性")
    private String visibility;

    @Size(max = 3000, groups = {Create.class, Update.class})
    @ApiModelProperty("正文")
    private String content;

    @Size(max = 20, groups = {Create.class, Update.class})
    @ApiModelProperty("心情")
    private String mood;

    @Size(max = 80, groups = {Create.class, Update.class})
    @ApiModelProperty("位置")
    private String location;

    @NotNull(groups = {Create.class, Update.class})
    @ApiModelProperty("置顶")
    private Boolean pinned;

    @NotNull(groups = {Create.class, Update.class})
    @ApiModelProperty("允许评论")
    private Boolean commentable;

    @Valid
    @NotNull(groups = {Create.class, Update.class})
    @Size(max = 9, groups = {Create.class, Update.class})
    @ApiModelProperty("配图")
    private List<ContentImageDto> images;
}
