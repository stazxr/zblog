package com.github.stazxr.zblog.friendlink.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.foundation.exception.ServiceException;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.friendlink.converter.FriendLinkConverter;
import com.github.stazxr.zblog.friendlink.domain.dto.FriendLinkAuditDto;
import com.github.stazxr.zblog.friendlink.domain.dto.FriendLinkDto;
import com.github.stazxr.zblog.friendlink.domain.dto.FriendLinkQueryDto;
import com.github.stazxr.zblog.friendlink.domain.entity.FriendLink;
import com.github.stazxr.zblog.friendlink.domain.enums.FriendLinkStatus;
import com.github.stazxr.zblog.friendlink.domain.vo.FriendLinkVo;
import com.github.stazxr.zblog.friendlink.error.FriendLinkErrorCode;
import com.github.stazxr.zblog.friendlink.mapper.FriendLinkMapper;
import com.github.stazxr.zblog.friendlink.service.FriendLinkService;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.http.UrlUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 友链管理业务实现层
 *
 * @author SunTao
 * @since 2021-03-16
 */
@Service
public class FriendLinkServiceImpl extends BaseServiceImpl<FriendLinkMapper, FriendLink> implements FriendLinkService {
    private final FriendLinkConverter friendLinkConverter;

    public FriendLinkServiceImpl(FriendLinkConverter friendLinkConverter) {
        this.friendLinkConverter = friendLinkConverter;
    }

    /**
     * 分页查询友链列表
     *
     * @param queryDto 查询参数
     * @return IPage<FriendLinkVo>
     */
    @Override
    public IPage<FriendLinkVo> queryFriendLinkListByPage(FriendLinkQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();
        if (StringUtils.isNotBlank(queryDto.getName())) {
            queryDto.setName(queryDto.getName().trim());
        }
        if (StringUtils.isNotBlank(queryDto.getUrl())) {
            queryDto.setUrl(queryDto.getUrl().trim());
        }
        // 分页查询
        Page<FriendLinkVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return baseMapper.selectFriendLinkList(page, queryDto);
    }

    /**
     * 查询友链详情
     *
     * @param friendLinkId 友链id
     * @return FriendLinkVo
     */
    @Override
    public FriendLinkVo queryFriendLinkDetail(Long friendLinkId) {
        FriendLinkVo friendLinkVo = baseMapper.selectFriendLinkDetail(friendLinkId);
        return ThrowUtils.requireNonNull(friendLinkVo, BaseErrorCode.ECOREA001);
    }

    /**
     * 新增友链
     *
     * @param friendLinkDto 友链信息
     */
    @Override
    public void addFriendLink(FriendLinkDto friendLinkDto) {
        // 获取友链信息
        FriendLink friendLink = friendLinkConverter.dtoToEntity(friendLinkDto);
        // 设置审批状态为已审批
        friendLink.setStatus(FriendLinkStatus.APPROVED.getStatus());
        // 新增时，不允许传入 FriendLinkId
        ThrowUtils.when(friendLink.getId() != null).system(BaseErrorCode.SCOREB001);
        // 友链信息检查
        checkFriendLink(friendLink);
        // 新增友链
        try {
            ThrowUtils.when(!save(friendLink)).system(BaseErrorCode.SCOREA001);
        } catch (DuplicateKeyException ex) {
            throw new ServiceException(FriendLinkErrorCode.ELINKA001, ex);
        }
    }

    /**
     * 编辑友链
     *
     * @param friendLinkDto 友链信息
     */
    @Override
    public void editFriendLink(FriendLinkDto friendLinkDto) {
        // 获取友链信息
        FriendLink friendLink = friendLinkConverter.dtoToEntity(friendLinkDto);
        // 判断友链是否存在
        FriendLink dbFriendLink = baseMapper.selectById(friendLink.getId());
        ThrowUtils.throwIfNull(dbFriendLink, BaseErrorCode.ECOREA001);
        // 友链信息检查
        checkFriendLink(friendLink);
        // 编辑友链
        try {
            ThrowUtils.throwIf(friendLink.getVersion() == null || !updateById(friendLink), BaseErrorCode.ECOREA005);
        } catch (DuplicateKeyException ex) {
            throw new ServiceException(FriendLinkErrorCode.ELINKA001, ex);
        }
    }

    /**
     * 审核友链
     *
     * @param auditDto 友链审核信息
     */
    @Override
    public void auditFriendLink(FriendLinkAuditDto auditDto) {
        // 判断友链是否存在
        FriendLink friendLink = baseMapper.selectById(auditDto.getFriendLinkId());
        ThrowUtils.throwIfNull(friendLink, BaseErrorCode.ECOREA001);
        // 判断友链状态是否为待审批
        boolean isPending = FriendLinkStatus.PENDING.getStatus().equals(friendLink.getStatus());
        ThrowUtils.throwIf(!isPending, FriendLinkErrorCode.ELINKA004);

        // 更新审核状态
        friendLink.setVersion(auditDto.getVersion());
        friendLink.setStatus(auditDto.getStatus());
        ThrowUtils.throwIf(friendLink.getVersion() == null || !updateById(friendLink), BaseErrorCode.ECOREA005);
    }

    /**
     * 删除友链
     *
     * @param friendLinkId 友链ID
     * @param version 乐观锁版本号
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFriendLink(Long friendLinkId, Integer version) {
        ThrowUtils.throwIf(baseMapper.deleteFriendLink(friendLinkId, version) != 1, BaseErrorCode.ECOREA005);
    }

    private void checkFriendLink(FriendLink friendLink) {
        // URL 标准化
        try {
            friendLink.setUrl(UrlUtils.normalize(friendLink.getUrl()));
        } catch (Exception e) {
            throw new ServiceException(FriendLinkErrorCode.ELINKA002, e);
        }
        boolean exists = existsByField(FriendLink::getUrl, friendLink.getUrl(), FriendLink::getId, friendLink.getId());
        ThrowUtils.throwIf(exists, FriendLinkErrorCode.ELINKA001);
    }
}
