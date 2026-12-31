package com.github.stazxr.zblog.governance.mapper;

import com.github.stazxr.zblog.core.base.BaseMapper;
import com.github.stazxr.zblog.log.domain.dto.LogInspectQueryDto;
import com.github.stazxr.zblog.governance.domain.entity.LogAlertEvent;
import com.github.stazxr.zblog.governance.domain.vo.LogEventVo;

import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 日志告警与恢复历史数据访问。 */
public interface LogAlertEventMapper extends BaseMapper<LogAlertEvent> {

    /** 统计符合条件的记录 */
    long countRecords(@Param("query") LogInspectQueryDto query);

    /** 查询单页记录 */
    List<LogEventVo> selectRecords(@Param("query") LogInspectQueryDto query);

    /** 记录告警及渠道状态。 */
    int addEvent(@Param("id") String id,
            @Param("title") String title,
            @Param("detail") String detail,
            @Param("station") String station,
            @Param("mail") String mail);

    /** 更新指定通知渠道状态。 */
    int updateDelivery(@Param("id") String id, @Param("station") boolean station, @Param("status") String status);

    /** 分批清理过期诊断记录。 */
    int deleteExpired(@Param("days") int days);
}
