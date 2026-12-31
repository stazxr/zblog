package com.github.stazxr.zblog.governance.mapper;

import com.github.stazxr.zblog.core.base.BaseMapper;
import com.github.stazxr.zblog.log.domain.dto.LogInspectQueryDto;
import com.github.stazxr.zblog.governance.domain.entity.LogNode;
import com.github.stazxr.zblog.governance.domain.vo.LogNodeVo;

import java.util.List;
import org.apache.ibatis.annotations.Param;

/** 日志节点健康快照数据访问。 */
public interface LogNodeMapper extends BaseMapper<LogNode> {

    /** 统计符合条件的记录 */
    long countRecords(@Param("query") LogInspectQueryDto query);

    /** 查询单页记录 */
    List<LogNodeVo> selectRecords(@Param("query") LogInspectQueryDto query);

    /** 查询最近两分钟的节点心跳。 */
    List<LogNode> activeNodes();

    /** 更新节点心跳和监控快照。 */
    int heartbeat(@Param("node") String node, @Param("metrics") String metrics);
}
