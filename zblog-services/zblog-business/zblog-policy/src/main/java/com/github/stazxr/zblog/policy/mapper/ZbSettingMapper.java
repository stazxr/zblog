package com.github.stazxr.zblog.policy.mapper;

import com.github.stazxr.zblog.core.base.BaseMapper;
import org.apache.ibatis.annotations.Param;

import com.github.stazxr.zblog.policy.domain.entity.ZbSetting;

/** 系统配置表数据访问 */
public interface ZbSettingMapper extends BaseMapper<ZbSetting> {

    /** 初始化配置版本 */
    int ensureSetting(@Param("key") String key, @Param("editor") Long editor);

    /** 仅更新期望版本 */
    int saveVersion(@Param("body") String body,
            @Param("editor") Long editor,
            @Param("key") String key,
            @Param("version") int version);

    /** 锁定告警策略并读取版本 */
    int lockAlertVersion();
}
