package com.github.stazxr.zblog.base.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 邮件配置数据访问层
 *
 * @author SunTao
 * @since 2026-12-20
 */
@Mapper
public interface MailCenterMapper {
    String selectMailConfig();

    int initMailConfig(@Param("userId") long userId);

    int updateMailConfig(@Param("body") String body, @Param("version") int version, @Param("userId") long userId);
}
