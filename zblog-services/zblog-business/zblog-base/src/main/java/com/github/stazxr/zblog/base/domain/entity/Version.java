package com.github.stazxr.zblog.base.domain.entity;

import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.core.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/**
 * 修订版本
 *
 * @author SunTao
 * @since 2022-10-14
 */
@Getter
@Setter
@TableName("version")
public class Version extends BaseEntity {
    private static final long serialVersionUID = -2864645948448605939L;

    /**
     * 版本id
     */
    @TableId
    private Long id;

    /**
     * 版本名称
     */
    private String versionName;

    /**
     * 修订内容
     */
    private String updateContent;

    /**
     * 版本排序，默认99999
     */
    private Integer sort;

    /** 发布时间，撤回时必须将数据库字段一并清空。 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private LocalDateTime publishedAt;
}
