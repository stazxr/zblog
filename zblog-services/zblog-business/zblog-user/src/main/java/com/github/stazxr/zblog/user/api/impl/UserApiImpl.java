package com.github.stazxr.zblog.user.api.impl;

import com.github.stazxr.zblog.user.api.UserApi;
import com.github.stazxr.zblog.user.api.model.UserProfile;
import com.github.stazxr.zblog.user.domain.dto.query.UserQueryDto;
import com.github.stazxr.zblog.user.domain.entity.User;
import com.github.stazxr.zblog.user.domain.vo.UserWechatAccountVo;
import com.github.stazxr.zblog.user.mapper.UserMapper;
import com.github.stazxr.zblog.user.mapper.UserWechatAccountMapper;
import com.github.stazxr.zblog.user.service.UserService;
import org.springframework.stereotype.Service;

/** 用户跨模块查询 */
@Service
public class UserApiImpl implements UserApi {
    private final UserMapper users;
    private final UserWechatAccountMapper accounts;
    private final UserService service;

    public UserApiImpl(UserMapper users, UserWechatAccountMapper accounts, UserService service) {
        this.users = users;
        this.accounts = accounts;
        this.service = service;
    }

    @Override
    public UserProfile profile(Long id) {
        User user = users.selectUserById(id);
        if (user == null) {
            return null;
        }
        UserProfile profile = new UserProfile();
        profile.setId(user.getId());
        profile.setNickname(user.getNickname());
        profile.setHeadImgUrl(user.getHeadImgUrl());
        return profile;
    }

    @Override
    public boolean isActive(Long id) {
        return users.countActiveUser(id) > 0;
    }

    @Override
    public UserWechatAccountVo wechatAccount(Long userId) {
        return accounts.selectByUserId(userId);
    }

    @Override
    public long countUsers() {
        UserQueryDto query = new UserQueryDto();
        query.setPage(1);
        query.setPageSize(1);
        return service.queryUserListByPage(query).getTotal();
    }
}
