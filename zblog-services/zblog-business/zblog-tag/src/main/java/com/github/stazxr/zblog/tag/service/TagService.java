package com.github.stazxr.zblog.tag.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.stazxr.zblog.core.base.BaseService;
import com.github.stazxr.zblog.tag.domain.dto.TagDto;
import com.github.stazxr.zblog.tag.domain.dto.TagQueryDto;
import com.github.stazxr.zblog.tag.domain.entity.Tag;
import com.github.stazxr.zblog.tag.domain.vo.TagVo;

import java.util.List;

/**
 * 文章标签服务层
 *
 * @author SunTao
 * @since 2021-01-17
 */
public interface TagService extends BaseService<Tag> {
    /**
     * 分页查询标签列表
     *
     * @param queryDto 查询参数
     * @return IPage<TagVo>
     */
    IPage<TagVo> queryTagListByPage(TagQueryDto queryDto);

    /**
     * 查询标签列表（公共）
     *
     * @param keyword 查询参数（标签名称）
     * @return List<TagVo>
     */
    List<TagVo> queryTagList(String keyword);

    /**
     * 查询标签详情
     *
     * @param tagId 标签ID
     * @return TagVo
     */
    TagVo queryTagDetail(Long tagId);

    /**
     * 新增标签
     *
     * @param tagDto 标签信息
     */
    void addTag(TagDto tagDto);

    /**
     * 编辑标签
     *
     * @param tagDto 标签信息
     */
    void editTag(TagDto tagDto);

    /**
     * 删除标签
     *
     * @param tagId 标签ID
     */
    void deleteTag(Long tagId);
}
