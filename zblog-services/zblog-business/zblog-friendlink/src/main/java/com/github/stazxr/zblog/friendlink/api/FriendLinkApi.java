package com.github.stazxr.zblog.friendlink.api;

import com.github.stazxr.zblog.friendlink.api.model.ApplyFriendLinkDto;
import com.github.stazxr.zblog.friendlink.api.model.PublishedFriendLink;

import java.util.List;
import java.util.Map;

/** 友链对外服务 */
public interface FriendLinkApi {
    /** 按类型查询已公开的友链 */
    Map<String, List<PublishedFriendLink>> queryFriendLinkList();

    /** 提交待审核的友链申请 */
    void applyFriendLink(ApplyFriendLinkDto friendLinkDto);

    /** 记录公开友链的访问及统计信息 */
    void recordFriendLinkClickLog(Long friendLinkId, String visitorId, String ip);
}
