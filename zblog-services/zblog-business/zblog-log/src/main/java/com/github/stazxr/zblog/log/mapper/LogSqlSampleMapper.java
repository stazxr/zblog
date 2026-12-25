package com.github.stazxr.zblog.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.stazxr.zblog.log.domain.dto.LogInspectQueryDto;
import com.github.stazxr.zblog.log.domain.entity.LogSqlSample;
import com.github.stazxr.zblog.log.domain.vo.LogSqlVo;
import com.github.stazxr.zblog.log.domain.vo.LogTraceVo;

import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 慢 SQL 和执行异常数据访问。 */
public interface LogSqlSampleMapper extends BaseMapper<LogSqlSample> {

    /** 统计符合条件的记录 */
    long countRecords(@Param("query") LogInspectQueryDto query);

    /** 查询单页记录 */
    List<LogSqlVo> selectRecords(@Param("query") LogInspectQueryDto query);

    /** 查询关联流水事件 */
    List<LogTraceVo> selectTrace(@Param("traceId") String traceId);

    /** 批量写入采样记录。 */
    int insertSamples(@Param("rows") List<LogSqlSample> rows);

    /** 分批清理过期诊断记录。 */
    int deleteExpired(@Param("days") int days);
}
