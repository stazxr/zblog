package com.github.stazxr.zblog.content.ext.domain.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.stazxr.zblog.core.base.BaseEntity;
import lombok.Getter;
import lombok.Setter;

/** 随笔 */
@Getter
@Setter
@TableName("essay")
public class Essay extends BaseEntity {
    private static final long serialVersionUID = 7797411742944174532L;

    /** 编号 */
    @TableId
    private Long id;

    /** 正文 */
    private String content;

    /** 心情 */
    private String mood;

    /** 位置 */
    private String location;

    /** 置顶 */
    private Boolean pinned;

    /** 允许评论 */
    private Boolean commentable;

    /** 点赞数 */
    private Integer likeCount;

    /** 评论数 */
    private Integer commentCount;

    /** 可见性 */
    private Integer visibility;

    /** 修改时间戳 */
    private Long modified;

    /**
     * 是否删除
     */
    @TableLogic
    private Boolean deleted;
}
