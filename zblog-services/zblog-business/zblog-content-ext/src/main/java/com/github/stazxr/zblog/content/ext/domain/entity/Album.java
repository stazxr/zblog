package com.github.stazxr.zblog.content.ext.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.core.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/** 相册 */
@Getter
@Setter
@TableName("album")
public class Album extends BaseEntity {
    private static final long serialVersionUID = 1L;

    /** 编号 */
    @TableId
    private Long id;

    /** 相册名称 */
    private String name;

    /** 简介 */
    private String description;

    /** 封面照片编号 */
    private Long coverId;

    /** 可见性 */
    private Integer visibility;

    /** 修改时间戳 */
    private Long modified;
}
