package com.github.stazxr.zblog.log.mapper;

import com.baomidou.mybatisplus.core.mapper.Mapper;
import com.github.stazxr.zblog.log.domain.entity.LogStatisticsMinute;
import com.github.stazxr.zblog.log.domain.vo.LogRankVo;
import com.github.stazxr.zblog.log.domain.vo.LogSummaryVo;
import com.github.stazxr.zblog.log.domain.vo.LogTrendVo;

import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 采样前分钟汇总数据访问。 */
public interface LogStatisticsMinuteMapper extends Mapper<LogStatisticsMinute> {

    /** 批量写入采样记录。 */
    int insertSamples(@Param("rows") List<LogStatisticsMinute> rows);

    /** 按接口统计完整分钟内的失败和慢请求数量。 */
    List<LogStatisticsMinute> alertCounts(@Param("minutes") int minutes);

    /** 分批清理过期诊断记录。 */
    int deleteExpired(@Param("days") int days);

    /** 汇总采样前的请求统计。 */
    LogSummaryVo summary(@Param("days") int days);

    /** 按小时或自然日汇总趋势。 */
    List<LogTrendVo> trend(@Param("days") int days);

    /** 查询请求量或平均耗时前十名。 */
    List<LogRankVo> ranking(@Param("days") int days, @Param("slow") boolean slow);
}
