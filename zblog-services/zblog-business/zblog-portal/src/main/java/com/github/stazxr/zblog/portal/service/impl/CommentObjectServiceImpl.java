package com.github.stazxr.zblog.portal.service.impl;

import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.content.ext.domain.enums.CommentType;
import com.github.stazxr.zblog.portal.domain.error.PortalErrorCode;
import com.github.stazxr.zblog.portal.service.CommentObjectService;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.portal.mapper.PortalMapper;
import org.springframework.stereotype.Service;

/**
 * 评论对象管理业务层
 *
 * @author SunTao
 * @since 2026-09-05
 */
@Service
public class CommentObjectServiceImpl implements CommentObjectService {
    private final PortalMapper portalMapper;

    /** 使用与文章详情相同的可见性条件。 */
    public CommentObjectServiceImpl(PortalMapper portalMapper) {
        this.portalMapper = portalMapper;
    }

    /**
     * 检查评论对象是否存在
     *
     * @param type     评论对象类型
     * @param objectId 评论对象ID
     */
    @Override
    public void checkExists(Integer type, String objectId) {
        ThrowUtils.throwIf(!CommentType.ARTICLE.getValue().equals(type) && !CommentType.MESSAGE.getValue().equals(type),
                PortalErrorCode.EPORTA005);
        if (CommentType.MESSAGE.getValue().equals(type)) {
            // 留言只校验 objectId 是否为 0
            ThrowUtils.throwIf(!"0".equals(objectId), PortalErrorCode.EPORTA002);
        }
        if (CommentType.ARTICLE.getValue().equals(type)) {
            ThrowUtils.throwIf(objectId == null || !objectId.matches("[1-9][0-9]{0,18}"), PortalErrorCode.EPORTA005);
            Long reader = SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null;
            java.math.BigInteger id = new java.math.BigInteger(objectId);
            ThrowUtils.throwIf(id.bitLength() > 63, PortalErrorCode.EPORTA005);
            ThrowUtils.throwIf(portalMapper.selectVisibleVersion(reader, id.longValue(), true) == null, PortalErrorCode.EPORTA005);
        }
    }
}
