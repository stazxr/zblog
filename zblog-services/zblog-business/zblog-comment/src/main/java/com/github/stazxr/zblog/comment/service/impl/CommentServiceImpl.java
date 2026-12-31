package com.github.stazxr.zblog.comment.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.audit.mapper.AuditRecordMapper;
import com.github.stazxr.zblog.audit.model.AuditRecord;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.comment.domain.dto.CommentAuditDto;
import com.github.stazxr.zblog.comment.domain.dto.query.CommentQueryDto;
import com.github.stazxr.zblog.comment.domain.entity.Comment;
import com.github.stazxr.zblog.comment.domain.enums.CommentStatus;
import com.github.stazxr.zblog.comment.error.CommentErrorCode;
import com.github.stazxr.zblog.comment.domain.vo.CommentVo;
import com.github.stazxr.zblog.comment.mapper.CommentMapper;
import com.github.stazxr.zblog.comment.service.CommentService;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评论管理业务实现层
 *
 * @author SunTao
 * @since 2026-09-01
 */
@Service
public class CommentServiceImpl extends BaseServiceImpl<CommentMapper, Comment> implements CommentService {
    private final AuditRecordMapper auditRecordMapper;

    public CommentServiceImpl(AuditRecordMapper auditRecordMapper) {
        this.auditRecordMapper = auditRecordMapper;
    }

    /**
     * 分页查询评论列表
     *
     * @param queryDto 查询参数
     * @return IPage<CommentVo>
     */
    @Override
    public IPage<CommentVo> queryCommentListByPage(CommentQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();

        // 分页查询
        Page<CommentVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return baseMapper.selectCommentList(page, queryDto);
    }

    /**
     * 查询评论详情
     *
     * @param commentId 评论id
     * @return CommentVo
     */
    @Override
    public CommentVo queryCommentDetail(Long commentId) {
        CommentVo commentVo = baseMapper.selectCommentDetail(commentId);
        if (commentVo != null) {
            AuditRecord auditRecord = auditRecordMapper.selectByOid(commentId);
            commentVo.setAuditRecord(auditRecord);
        }
        return ThrowUtils.requireNonNull(commentVo, BaseErrorCode.ECOREA001);
    }

    /**
     * 审核评论
     *
     * @param auditDto 评论审核信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditComment(CommentAuditDto auditDto) {
        Comment dbComment = baseMapper.selectById(auditDto.getCommentId());
        boolean commentNotExist = dbComment == null || CommentStatus.DELETED.getValue().equals(dbComment.getStatus());
        ThrowUtils.throwIf(commentNotExist, BaseErrorCode.ECOREA001);
        boolean isPending = CommentStatus.PENDING.getValue().equals(dbComment.getStatus());
        boolean isManual = CommentStatus.MANUAL.getValue().equals(dbComment.getStatus());
        ThrowUtils.throwIf(!isPending && !isManual, CommentErrorCode.ECOMNA001);
        Integer expected = dbComment.getStatus();
        dbComment.setStatus(auditDto.getStatus());
        dbComment.setAuditReason(auditDto.getReason());
        ThrowUtils.throwIf(baseMapper.auditIfUnchanged(dbComment, expected) != 1, BaseErrorCode.ECOREA005);
        if (dbComment.getParentId() != 0 && CommentStatus.NORMAL.getValue().equals(auditDto.getStatus())) {
            baseMapper.incrementReplyCount(dbComment.getParentId());
        }
    }

    /**
     * 删除评论
     *
     * @param commentId 评论id
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId) {
        Comment dbComment = baseMapper.selectById(commentId);
        boolean commentNotExist = dbComment == null || CommentStatus.DELETED.getValue().equals(dbComment.getStatus());
        ThrowUtils.throwIf(commentNotExist, BaseErrorCode.ECOREA001);
        ThrowUtils.throwIf(baseMapper.deleteComment(commentId, dbComment.getStatus()) != 1, BaseErrorCode.ECOREA005);
        if (dbComment.getParentId() != 0 && CommentStatus.NORMAL.getValue().equals(dbComment.getStatus())) {
            baseMapper.decrementReplyCount(dbComment.getParentId());
        }
    }
}
