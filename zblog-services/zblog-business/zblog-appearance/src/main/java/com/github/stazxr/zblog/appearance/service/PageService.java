package com.github.stazxr.zblog.appearance.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.appearance.domain.dto.PageDto;
import com.github.stazxr.zblog.appearance.domain.dto.query.PageQueryDto;
import com.github.stazxr.zblog.appearance.domain.entity.Page;
import com.github.stazxr.zblog.appearance.domain.vo.PageVo;
import com.github.stazxr.zblog.core.base.BaseService;

import java.util.List;

/**
 * 页面管理业务层
 *
 * @author SunTao
 * @since 2026-06-13
 */
public interface PageService extends BaseService<Page> {
    /**
     * 分页查询页面列表
     *
     * @param queryDto 查询参数
     * @return IPage<PageVo>
     */
    IPage<PageVo> queryPageListByPage(PageQueryDto queryDto);

    /**
     * 查询页面列表
     *
     * @param queryDto 查询参数
     * @return List<PageVo>
     */
    List<PageVo> queryPageList(PageQueryDto queryDto);

    /**
     * 查询页面详情
     *
     * @param pageId 页面id
     * @return PageVo
     */
    PageVo queryPageDetail(Long pageId);

    /**
     * 新增页面
     *
     * @param pageDto 页面信息
     */
    void addPage(PageDto pageDto);

    /**
     * 编辑页面
     *
     * @param pageDto 页面信息
     */
    void editPage(PageDto pageDto);

    /**
     * 删除页面
     *
     * @param pageId 页面id
     */
    void deletePage(Long pageId);
}
