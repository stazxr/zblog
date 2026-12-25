package com.github.stazxr.zblog.log.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import java.util.List;
import org.apache.ibatis.annotations.Param;

import com.github.stazxr.zblog.log.domain.entity.LogRequestStage;

/** 已采集请求的阶段时间与语句统计数据访问。 */
public interface LogRequestStageMapper extends BaseMapper<LogRequestStage> {

    /** 批量写入采样记录。 */
    int insertSamples(@Param("rows") List<LogRequestStage> rows);

    /** 分批清理过期诊断记录。 */
    int deleteExpired(@Param("days") int days);
}
