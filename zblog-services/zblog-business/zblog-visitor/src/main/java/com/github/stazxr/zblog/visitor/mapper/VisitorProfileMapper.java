package com.github.stazxr.zblog.visitor.mapper;

import com.github.stazxr.zblog.core.base.BaseMapper;
import com.github.stazxr.zblog.visitor.domain.entity.VisitorProfile;

/**
 * 访客展示信息管理数据层
 *
 * @author SunTao
 * @since 2026-07-19
 */
public interface VisitorProfileMapper extends BaseMapper<VisitorProfile> {
    /** 仅在访客尚无资料时创建默认昵称与头像 */
    int createIfAbsent(VisitorProfile profile);
}
