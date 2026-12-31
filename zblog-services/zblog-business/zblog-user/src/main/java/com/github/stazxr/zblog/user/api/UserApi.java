package com.github.stazxr.zblog.user.api;

import com.github.stazxr.zblog.user.api.model.UserProfile;
import com.github.stazxr.zblog.user.domain.vo.UserWechatAccountVo;

/** 用户模块对内查询接口 */
public interface UserApi {
    /**
     * 查询站点作者资料
     *
     * @param id 用户编号
     * @return 公开资料，未找到时返回 null
     */
    UserProfile profile(Long id);

    /**
     * 检查账号能否接收告警
     *
     * @param id 用户编号
     * @return 账号是否有效
     */
    boolean isActive(Long id);

    /**
     * 查询文章同步所用的微信账号
     *
     * @param userId 用户编号
     * @return 账号配置，未配置时返回 null
     */
    UserWechatAccountVo wechatAccount(Long userId);

    /**
     * 统计首页用户数量
     *
     * @return 用户总数
     */
    long countUsers();
}
