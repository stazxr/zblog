package com.github.stazxr.zblog.governance.mapper;

import com.github.stazxr.zblog.core.base.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import com.github.stazxr.zblog.governance.domain.entity.LogAlarmState;

/** 按规则及对象隔离告警冷却期数据访问。 */
public interface LogAlarmStateMapper extends BaseMapper<LogAlarmState> {

    /** 按已读取的规则键重置告警冷却状态。 */
    int clearStates(@Param("keys") List<String> keys);

    /** 查询当前告警键。 */
    List<String> selectKeys();

    /** 首次触发告警。 */
    int register(@Param("key") String key);

    /** 冷却期结束后更新告警时间。 */
    int renew(@Param("key") String key, @Param("minutes") int minutes);

    /** 清除已恢复的告警。 */
    int removeState(@Param("key") String key);
}
