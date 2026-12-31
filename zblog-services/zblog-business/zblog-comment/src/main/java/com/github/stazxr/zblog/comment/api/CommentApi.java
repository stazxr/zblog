package com.github.stazxr.zblog.comment.api;

import com.github.stazxr.zblog.comment.domain.entity.Comment;
import com.github.stazxr.zblog.comment.domain.entity.CommentLike;

/** 门户评论读写接口 */
public interface CommentApi {
    /**
     * 查询评论，供门户校验状态和归属
     *
     * @param id 评论编号
     * @return 评论记录，不存在时返回 null
     */
    Comment find(Long id);

    /**
     * 写入已完成审核判定的评论并维护回复数
     *
     * @param comment 新评论
     */
    void save(Comment comment);

    /**
     * 根据原状态删除评论并维护回复数
     *
     * @param comment 已完成权限校验的评论
     */
    void delete(Comment comment);

    /**
     * 切换点赞状态并同步点赞数
     *
     * @param like 点赞身份与评论编号
     * @param ip 请求来源地址
     */
    void toggleLike(CommentLike like, String ip);
}
