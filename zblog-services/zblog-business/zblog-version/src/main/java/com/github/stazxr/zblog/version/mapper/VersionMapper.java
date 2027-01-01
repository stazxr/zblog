package com.github.stazxr.zblog.version.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.core.base.BaseMapper;
import com.github.stazxr.zblog.version.api.model.PublishedVersion;
import com.github.stazxr.zblog.version.domain.dto.VersionQueryDto;
import com.github.stazxr.zblog.version.domain.entity.Version;
import com.github.stazxr.zblog.version.domain.vo.VersionVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 版本维护数据层
 *
 * @author SunTao
 * @since 2022-10-14
 */
@Mapper
public interface VersionMapper extends BaseMapper<Version> {
    /**
     * 分页查询版本列表
     *
     * @param page     分页参数
     * @param queryDto 查询参数
     * @return IPage<VersionVo>
     */
    IPage<VersionVo> selectVersionList(Page<VersionVo> page, @Param("query") VersionQueryDto queryDto);

    /**
     * 查询版本详情
     *
     * @param versionId 版本id
     * @return VersionVo
     */
    VersionVo selectVersionDetail(@Param("versionId") Long versionId);

    /**
     * 按发布时间倒序查询已公开的版本
     *
     * @param page 分页参数
     * @return 公开版本分页结果
     */
    IPage<PublishedVersion> selectPublishedVersions(Page<PublishedVersion> page);

    /**
     * 仅删除版本号匹配且尚未发布的草稿
     *
     * @param versionId 修订版本主键
     * @param version 乐观锁版本号
     * @return 删除行数
     */
    int deleteDraft(@Param("versionId") Long versionId, @Param("version") Integer version);

    /**
     * 查询门户最新发布的版本名称
     *
     * @return 最新版本名称，无已发布版本时返回 null
     */
    String selectLatestPublishedVersionName();
}
