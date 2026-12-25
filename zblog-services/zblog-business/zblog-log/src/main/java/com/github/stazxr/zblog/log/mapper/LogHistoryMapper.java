package com.github.stazxr.zblog.log.mapper;

import com.baomidou.mybatisplus.core.mapper.Mapper;
import com.github.stazxr.zblog.log.domain.dto.LogInspectQueryDto;
import com.github.stazxr.zblog.log.domain.entity.LogHistory;
import com.github.stazxr.zblog.log.domain.vo.LogHistoryVo;

import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 离线历史日志数据访问。 */
public interface LogHistoryMapper extends Mapper<LogHistory> {

    /** 统计符合条件的记录 */
    long countRecords(@Param("query") LogInspectQueryDto query);

    /** 查询单页记录 */
    List<LogHistoryVo> selectRecords(@Param("query") LogInspectQueryDto query);

    /** 检查在线和历史表中是否已有该日志。 */
    int countStored(@Param("id") Long id, @Param("day") LocalDate day);

    /** 写入历史快照。 */
    int insertHistory(@Param("row") LogHistory row);
    /** 批量写入历史，冲突时交由事务整体回滚。 */
    int insertBatchRecords(@Param("rows") List<LogHistory> rows);
}
