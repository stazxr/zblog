package com.github.stazxr.zblog.version.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.core.base.BaseServiceImpl;
import com.github.stazxr.zblog.foundation.exception.ServiceException;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.version.converter.VersionConverter;
import com.github.stazxr.zblog.version.domain.dto.VersionDto;
import com.github.stazxr.zblog.version.domain.dto.VersionQueryDto;
import com.github.stazxr.zblog.version.domain.entity.Version;
import com.github.stazxr.zblog.version.error.VersionErrorCode;
import com.github.stazxr.zblog.version.domain.vo.VersionVo;
import com.github.stazxr.zblog.version.mapper.VersionMapper;
import com.github.stazxr.zblog.version.service.VersionService;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 修订版本业务实现层
 *
 * @author SunTao
 * @since 2022-10-14
 */
@Service
public class VersionServiceImpl extends BaseServiceImpl<VersionMapper, Version> implements VersionService {
    private final VersionConverter versionConverter;

    public VersionServiceImpl(VersionConverter versionConverter) {
        this.versionConverter = versionConverter;
    }

    /**
     * 分页查询版本列表
     *
     * @param queryDto 查询参数
     * @return IPage<VersionVo>
     */
    @Override
    public IPage<VersionVo> queryVersionListByPage(VersionQueryDto queryDto) {
        // 参数检查
        queryDto.checkPage();
        if (queryDto.getVersionName() != null) {
            queryDto.setVersionName(queryDto.getVersionName().trim());
        }
        if (queryDto.getUpdateContent() != null) {
            queryDto.setUpdateContent(queryDto.getUpdateContent().trim());
        }
        // 分页查询
        Page<VersionVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return baseMapper.selectVersionList(page, queryDto);
    }

    /**
     * 查询版本详情
     *
     * @param versionId 版本id
     * @return VersionVo
     */
    @Override
    public VersionVo queryVersionDetail(Long versionId) {
        VersionVo versionVo = baseMapper.selectVersionDetail(versionId);
        return ThrowUtils.requireNonNull(versionVo, BaseErrorCode.ECOREA001);
    }

    /**
     * 新增版本
     *
     * @param versionDto 版本
     */
    @Override
    public void addVersion(VersionDto versionDto) {
        // 获取版本信息
        Version version = versionConverter.dtoToEntity(versionDto);
        // 版本信息检查
        checkVersion(version);
        // 新增版本
        version.setPublishedTime(versionDto.getPublished() ? LocalDateTime.now() : null);
        persistVersion(version, true);
    }

    /**
     * 编辑版本
     *
     * @param versionDto 版本
     */
    @Override
    public void editVersion(VersionDto versionDto) {
        // 获取版本信息
        Version version = versionConverter.dtoToEntity(versionDto);
        // 判断版本是否存在
        Version dbVersion = baseMapper.selectById(version.getId());
        ThrowUtils.requireNonNull(dbVersion, BaseErrorCode.ECOREA001);
        // 版本信息检查
        checkVersion(version);
        // 编辑版本
        if (versionDto.getPublished()) {
            // 修改公开说明时保留原发布时间，撤回后再次发布则按新时间展示
            version.setPublishedTime(dbVersion.getPublishedTime() == null ? LocalDateTime.now() : dbVersion.getPublishedTime());
        }
        persistVersion(version, false);
    }

    /**
     * 删除版本
     *
     * @param versionId 版本ID
     * @param version 读取时的乐观锁版本
     */
    @Override
    public void deleteVersion(Long versionId, Integer version) {
        // 判断版本是否存在
        int deleted = baseMapper.deleteDraft(versionId, version);
        ThrowUtils.throwIf(deleted != 1, VersionErrorCode.EVERSA001);
    }

    /**
     * 查询最新发布的版本名称
     *
     * @return 最新版本名称，无已发布版本时返回 null
     */
    @Override
    public String queryLatestVersionName() {
        return baseMapper.selectLatestPublishedVersionName();
    }

    private void checkVersion(Version version) {
        // 检查版本名称是否存在
        version.setVersionName(version.getVersionName().trim());
        version.setUpdateContent(version.getUpdateContent().trim());
        boolean exists = existsByField(Version::getVersionName, version.getVersionName(), Version::getId, version.getId());
        ThrowUtils.throwIf(exists, VersionErrorCode.EVERSA000);
    }

    /**
     * 保存版本，处理通过预检查后仍可能发生的并发重名和编辑冲突
     *
     * @param version 版本信息
     * @param create 是否新增
     */
    private void persistVersion(Version version, boolean create) {
        try {
            if (create) {
                ThrowUtils.when(!save(version)).system(BaseErrorCode.SCOREA001);
            } else {
                ThrowUtils.throwIf(!updateById(version), VersionErrorCode.EVERSA001);
            }
        } catch (DuplicateKeyException ex) {
            throw new ServiceException(VersionErrorCode.EVERSA000, ex);
        }
    }
}
