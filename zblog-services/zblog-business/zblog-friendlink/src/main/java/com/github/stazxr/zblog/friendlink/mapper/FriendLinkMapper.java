package com.github.stazxr.zblog.friendlink.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.core.base.BaseMapper;
import com.github.stazxr.zblog.friendlink.api.model.PublishedFriendLink;
import com.github.stazxr.zblog.friendlink.domain.dto.FriendLinkQueryDto;
import com.github.stazxr.zblog.friendlink.domain.entity.FriendLink;
import com.github.stazxr.zblog.friendlink.domain.vo.FriendLinkVo;

import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
 * 友链管理数据层
 *
 * @author SunTao
 * @since 2021-03-16
 */
public interface FriendLinkMapper extends BaseMapper<FriendLink> {
    /**
     * 分页查询友链列表
     *
     * @param queryDto 查询参数
     * @return IPage<FriendLinkVo>
     */
    IPage<FriendLinkVo> selectFriendLinkList(@Param("page") Page<FriendLinkVo> page, @Param("query") FriendLinkQueryDto queryDto);

    /**
     * 查询友链详情
     *
     * @param friendLinkId 友链id
     * @return FriendLinkVo
     */
    FriendLinkVo selectFriendLinkDetail(@Param("friendLinkId") Long friendLinkId);

    /**
     * 查询前台友链列表
     *
     * @return 按展示顺序排列的公开友链
     */
    List<PublishedFriendLink> selectWebFriendLinkList();

    /** 判断友链是否允许在门户展示 */
    boolean isPublished(@Param("id") Long id);

    /** 仅删除版本匹配的友链 */
    int deleteFriendLink(@Param("id") Long id, @Param("version") Integer version);

    /**
     * 查询健康检测友链列表
     *
     * @return FriendLinkVoList
     */
    List<FriendLinkVo> selectHealthCheckFriendLinkList();
}
