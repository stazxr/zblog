package com.github.stazxr.zblog.version.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.core.base.BaseService;
import com.github.stazxr.zblog.version.domain.dto.VersionDto;
import com.github.stazxr.zblog.version.domain.dto.VersionQueryDto;
import com.github.stazxr.zblog.version.domain.entity.Version;
import com.github.stazxr.zblog.version.domain.vo.VersionVo;

/**
 * 修订版本业务层
 *
 * @author SunTao
 * @since 2022-10-14
 */
public interface VersionService extends BaseService<Version> {
    /**
     * 分页查询版本列表
     *
     * @param queryDto 查询参数
     * @return IPage<VersionVo>
     */
    IPage<VersionVo> queryVersionListByPage(VersionQueryDto queryDto);

    /**
     * 查询版本详情
     *
     * @param versionId 版本id
     * @return VersionVo
     */
    VersionVo queryVersionDetail(Long versionId);

    /**
     * 新增版本
     *
     * @param versionDto 版本
     */
    void addVersion(VersionDto versionDto);

    /**
     * 编辑版本
     *
     * @param versionDto 版本
     */
    void editVersion(VersionDto versionDto);

    /**
     * 删除版本
     *
     * @param versionId 版本ID
     * @param version 读取时的乐观锁版本
     */
    void deleteVersion(Long versionId, Integer version);

    /**
     * 查询最新发布的版本名称
     *
     * @return 最新版本名称，无已发布版本时返回 null
     */
    String queryLatestVersionName();
}
