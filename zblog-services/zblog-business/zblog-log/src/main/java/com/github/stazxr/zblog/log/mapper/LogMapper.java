package com.github.stazxr.zblog.log.mapper;

import com.github.stazxr.zblog.log.domain.entity.LogHistory;
import com.github.stazxr.zblog.log.domain.vo.LogFailureVo;
import com.github.stazxr.zblog.log.domain.vo.LogPartitionVo;
import com.github.stazxr.zblog.log.domain.vo.LogTraceVo;
import java.time.LocalDate;
import java.time.LocalDateTime;
import com.github.stazxr.zblog.log.domain.vo.LogErrorCountVo;
import java.util.List;
import java.util.Map;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.stazxr.zblog.log.domain.dto.LogQueryDto;
import com.github.stazxr.zblog.log.domain.entity.Log;
import com.github.stazxr.zblog.log.domain.vo.LogVo;
import com.github.stazxr.zblog.log.domain.vo.LogIncidentVo;
import com.github.stazxr.zblog.log.domain.vo.LogAuditVo;
import com.github.stazxr.zblog.log.domain.dto.LogAuditQueryDto;
import com.github.stazxr.zblog.log.domain.dto.LogIncidentDto;
import com.github.stazxr.zblog.log.domain.dto.LogRangeQueryDto;
import com.github.stazxr.zblog.log.domain.vo.LogDetailVo;
import org.apache.ibatis.annotations.Param;

/**
 * 日志数据持久层
 *
 * @author SunTao
 * @since 2021-05-16
 */
public interface LogMapper extends BaseMapper<Log> {

    /**
     * 查询日志列表
     *
     * @param page  分页参数
     * @param param 查询参数
     * @return LogVoList
     */
    IPage<LogVo> selectLogList(@Param("page") Page<LogVo> page, @Param("query") LogQueryDto param);

    /**
     * 查询日志详情
     *
     * @param logId 日志id
     * @param logType 日志类型
     * @return 日志内容及异常信息
     */
    LogDetailVo selectLogExpDetail(@Param("logId") Long logId, @Param("logType") int logType);

    /**
     * 查询操作日志归档主键和分区日期
     *
     * @param queryDto 查询参数
     */
    List<String> archiveIds(LogQueryDto queryDto);

    /** @return 最近时间范围内按接口和错误码汇总的异常 */
    List<LogIncidentVo> incidents(@Param("days") int days);

    /** @return 实际更新的异常组数量 */
    int handleIncident(@Param("dto") LogIncidentDto dto, @Param("editor") String editor);

    /** @return 符合条件的最近 200 条字段变更 */
    List<LogAuditVo> audit(LogAuditQueryDto queryDto);

    /** 查询关联流水事件 */
    List<LogTraceVo> selectTrace(@Param("traceId") String traceId);

    /** 统计到期记录。 */
    long countExpired(@Param("policy") Map<String,Integer> policy);

    /** 读取一批到期快照。 */
    List<Map<String,String>> selectExpired(@Param("policy") Map<String,Integer> policy);

    /** 按复合主键读取待迁移记录。 */
    List<Map<String,String>> selectForArchive(@Param("keys") List<LogHistory> keys);

    /** 仅删除已迁移的原始记录。 */
    int deleteArchived(@Param("keys") List<LogHistory> keys);

    /** 查询最近失败记录。 */
    List<LogFailureVo> recentFailures(@Param("days") int days);

    /** 查询分区估算行数。 */
    List<LogPartitionVo> partitions();

    /** 申请当前数据库的维护锁。 */
    Integer acquireMaintenance();

    /** 释放本连接持有的维护锁。 */
    Integer releaseMaintenance();

    /** 读取最后月分区的日期上界。 */
    LocalDate partitionEnd();

    /** 仅使用服务端年月生成的分区名称与日期。 */
    int extendPartition(@Param("month") LocalDate month);

    /** 按错误码汇总左闭右开时间窗口中的失败请求，仅返回达到阈值的分组。 */
    List<LogErrorCountVo> countFrequentErrors(@Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end, @Param("threshold") int threshold, @Param("fallback") String fallback);
}
