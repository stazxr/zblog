package com.github.stazxr.zblog.base.service.impl;

import java.time.LocalDateTime;
import org.springframework.dao.DuplicateKeyException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.base.converter.VersionConverter;
import com.github.stazxr.zblog.base.domain.dto.VersionDto;
import com.github.stazxr.zblog.base.domain.dto.query.VersionQueryDto;
import com.github.stazxr.zblog.base.domain.entity.Version;
import com.github.stazxr.zblog.base.domain.error.VersionErrorCode;
import com.github.stazxr.zblog.base.domain.vo.VersionVo;
import com.github.stazxr.zblog.base.mapper.VersionMapper;
import com.github.stazxr.zblog.base.service.VersionService;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 版本维护业务实现层
 *
 * @author SunTao
 * @since 2022-10-14
 */
@Service
@RequiredArgsConstructor
public class VersionServiceImpl extends ServiceImpl<VersionMapper, Version> implements VersionService {
    private final VersionMapper versionMapper;

    private final VersionConverter versionConverter;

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
        if (queryDto.getPage() < 1 || queryDto.getPageSize() < 1 || queryDto.getPageSize() > 100) {
            throw new IllegalArgumentException("分页参数超出范围");
        }
        if (queryDto.getVersionName() != null) {
            queryDto.setVersionName(queryDto.getVersionName().trim());
        }
        if (queryDto.getUpdateContent() != null) {
            queryDto.setUpdateContent(queryDto.getUpdateContent().trim());
        }
        // 分页查询
        Page<VersionVo> page = new Page<>(queryDto.getPage(), queryDto.getPageSize());
        return versionMapper.selectVersionList(page, queryDto);
    }

    /**
     * 查询版本详情
     *
     * @param versionId 版本id
     * @return VersionVo
     */
    @Override
    public VersionVo queryVersionDetail(Long versionId) {
        VersionVo versionVo = versionMapper.selectVersionDetail(versionId);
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
        // 新增时，不允许传入 VersionId
        ThrowUtils.when(version.getId() != null).system(BaseErrorCode.SCOREB001);
        // 版本信息检查
        checkVersion(version);
        // 新增版本
        version.setVersion(1);
        version.setPublishedAt(versionDto.getPublished() ? LocalDateTime.now() : null);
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
        Version dbVersion = versionMapper.selectById(version.getId());
        ThrowUtils.requireNonNull(dbVersion, BaseErrorCode.ECOREA001);
        // 版本信息检查
        checkVersion(version);
        // 编辑版本
        version.setVersion(versionDto.getVersion());
        // 修改公开说明时保留原发布时间，撤回后再次发布则按新时间展示。
        if (versionDto.getPublished()) {
            version.setPublishedAt(dbVersion.getPublishedAt() == null ? LocalDateTime.now() : dbVersion.getPublishedAt());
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
        int deleted = versionMapper.delete(queryBuild().eq(Version::getId, versionId)
                .eq(Version::getVersion, version).isNull(Version::getPublishedAt));
        ThrowUtils.throwIf(deleted != 1, VersionErrorCode.EVERSA001);
    }

    private void checkVersion(Version version) {
        // 检查版本名称是否存在
        version.setVersionName(version.getVersionName().trim());
        version.setUpdateContent(version.getUpdateContent().trim());
        ThrowUtils.throwIf(checkVersionNameExist(version), VersionErrorCode.EVERSA000);
    }

    private boolean checkVersionNameExist(Version version) {
        if (version.getVersionName() != null) {
            LambdaQueryWrapper<Version> queryWrapper = queryBuild().eq(Version::getVersionName, version.getVersionName());
            if (version.getId() != null) {
                queryWrapper.ne(Version::getId, version.getId());
            }
            return versionMapper.exists(queryWrapper);
        }
        return false;
    }

    private LambdaQueryWrapper<Version> queryBuild() {
        return Wrappers.lambdaQuery();
    }

    /**
     * 保存版本，处理通过预检查后仍可能发生的并发重名和编辑冲突。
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
            ThrowUtils.throwIf(true, VersionErrorCode.EVERSA000);
        }
    }
}
