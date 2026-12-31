package com.github.stazxr.zblog.governance.mapper;

import com.baomidou.mybatisplus.core.mapper.Mapper;
import com.github.stazxr.zblog.log.domain.dto.LogInspectQueryDto;
import com.github.stazxr.zblog.governance.domain.entity.LogNodeSample;
import com.github.stazxr.zblog.governance.domain.vo.LogWriteTrendVo;

import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 日志写入节点分钟趋势数据访问。 */
public interface LogNodeSampleMapper extends Mapper<LogNodeSample> {

    /** 查询最近一天写入量 */
    List<LogWriteTrendVo> selectTrend(@Param("query") LogInspectQueryDto query);

    /** 保存本次心跳的写入增量。 */
    int insertSample(@Param("node") String node,
            @Param("written") long written,
            @Param("failed") long failed,
            @Param("dropped") long dropped);

    /** 分批清理过期诊断记录。 */
    int deleteExpired(@Param("days") int days);
}
