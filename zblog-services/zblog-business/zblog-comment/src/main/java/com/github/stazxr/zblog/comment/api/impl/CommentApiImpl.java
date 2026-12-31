package com.github.stazxr.zblog.comment.api.impl;

import com.github.stazxr.zblog.comment.domain.entity.Comment;
import com.github.stazxr.zblog.comment.domain.entity.CommentLike;
import com.github.stazxr.zblog.comment.api.CommentApi;
import com.github.stazxr.zblog.comment.domain.enums.CommentStatus;
import com.github.stazxr.zblog.comment.mapper.CommentMapper;
import com.github.stazxr.zblog.comment.mapper.CommentLikeMapper;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.util.net.IpRegionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** 统一维护门户评论及关联计数 */
@Service
public class CommentApiImpl implements CommentApi {
    private final CommentMapper comments;
    private final CommentLikeMapper likes;

    public CommentApiImpl(CommentMapper comments, CommentLikeMapper likes) {
        this.comments = comments;
        this.likes = likes;
    }

    @Override
    public Comment find(Long id) {
        return comments.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Comment comment) {
        comments.insert(comment);
        if (isVisibleReply(comment)) {
            comments.incrementReplyCount(comment.getParentId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Comment comment) {
        int deleted = comments.deleteComment(comment.getId(), comment.getStatus());
        ThrowUtils.throwIf(deleted != 1, BaseErrorCode.ECOREA005);
        if (isVisibleReply(comment)) {
            comments.decrementReplyCount(comment.getParentId());
        }
    }

    private boolean isVisibleReply(Comment comment) {
        return comment.getParentId() != null && comment.getParentId() != 0
                && CommentStatus.NORMAL.getValue().equals(comment.getStatus());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleLike(CommentLike like, String ip) {
        if (likes.isLiked(like)) {
            likes.deleteCommentLike(like);
            comments.decrementLikeCount(like.getCommentId());
            return;
        }
        like.setId(SequenceUtils.getId());
        like.setIpAddress(ip);
        like.setIpSource(IpRegionUtils.getRegion(ip));
        like.setCreateTime(LocalDateTime.now());
        likes.insert(like);
        comments.incrementLikeCount(like.getCommentId());
    }
}
