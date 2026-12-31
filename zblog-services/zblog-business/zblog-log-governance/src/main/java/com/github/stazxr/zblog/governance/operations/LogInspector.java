package com.github.stazxr.zblog.governance.operations;

import com.github.stazxr.zblog.governance.domain.vo.LogEventVo;

import com.github.stazxr.zblog.governance.domain.vo.LogNodeVo;

import com.github.stazxr.zblog.log.domain.dto.LogInspectQueryDto;
import com.github.stazxr.zblog.governance.domain.vo.LogInspectVo;
import com.github.stazxr.zblog.governance.mapper.LogAlertEventMapper;
import com.github.stazxr.zblog.log.mapper.LogHistoryMapper;
import com.github.stazxr.zblog.governance.mapper.LogNodeMapper;
import com.github.stazxr.zblog.log.mapper.LogSqlSampleMapper;
import com.github.stazxr.zblog.governance.mapper.LogNodeSampleMapper;
import com.github.stazxr.zblog.log.mapper.LogRequestStageMapper;
import com.github.stazxr.zblog.log.mapper.LogMapper;
import com.github.stazxr.zblog.log.mapper.LogChangeMapper;
import org.springframework.stereotype.Component;
import com.github.stazxr.zblog.log.domain.entity.LogRequestStage;
import com.github.stazxr.zblog.log.domain.vo.*;
import java.util.*;

/** 分离在线诊断与历史检索，所有检索值使用绑定变量。 */
@Component
public class LogInspector {
    private final LogAlertEventMapper logAlertEventMapper;
    private final LogHistoryMapper logHistoryMapper;
    private final LogNodeMapper logNodeMapper;
    private final LogSqlSampleMapper logSqlSampleMapper;
    private final LogNodeSampleMapper logNodeSampleMapper;
    private final LogRequestStageMapper logRequestStageMapper;
    private final LogMapper logMapper;
    private final LogChangeMapper logChangeMapper;

    /** 注入诊断数据源。 */
    public LogInspector(LogAlertEventMapper logAlertEventMapper,
            LogHistoryMapper logHistoryMapper,
            LogNodeMapper logNodeMapper,
            LogSqlSampleMapper logSqlSampleMapper,
            LogNodeSampleMapper logNodeSampleMapper,
            LogRequestStageMapper logRequestStageMapper,
            LogMapper logMapper,
            LogChangeMapper logChangeMapper) {
        this.logAlertEventMapper = logAlertEventMapper;
        this.logHistoryMapper = logHistoryMapper;
        this.logNodeMapper = logNodeMapper;
        this.logSqlSampleMapper = logSqlSampleMapper;
        this.logNodeSampleMapper = logNodeSampleMapper;
        this.logRequestStageMapper = logRequestStageMapper;
        this.logMapper = logMapper;
        this.logChangeMapper = logChangeMapper;
    }

    /** 按筛选条件分页查询告警历史。 */
    public LogInspectVo<LogEventVo> events(LogInspectQueryDto query) {
        LogInspectVo<LogEventVo> result = new LogInspectVo<>();
        result.setTotal(logAlertEventMapper.countRecords(query));
        result.setRows(logAlertEventMapper.selectRecords(query));
        return result;
    }

    /** 按筛选条件分页查询归档记录。 */
    public LogInspectVo<LogHistoryVo> history(LogInspectQueryDto query) {
        LogInspectVo<LogHistoryVo> result = new LogInspectVo<>();
        result.setTotal(logHistoryMapper.countRecords(query));
        result.setRows(logHistoryMapper.selectRecords(query));
        return result;
    }

    /** 按筛选条件分页查询节点状态。 */
    public LogInspectVo<LogNodeVo> nodes(LogInspectQueryDto query) {
        LogInspectVo<LogNodeVo> result = new LogInspectVo<>();
        result.setTotal(logNodeMapper.countRecords(query));
        result.setRows(logNodeMapper.selectRecords(query));
        result.setTrend(logNodeSampleMapper.selectTrend(query));
        return result;
    }

    /** 按筛选条件分页查询慢 SQL。 */
    public LogInspectVo<LogSqlVo> sql(LogInspectQueryDto query) {
        LogInspectVo<LogSqlVo> result = new LogInspectVo<>();
        result.setTotal(logSqlSampleMapper.countRecords(query));
        result.setRows(logSqlSampleMapper.selectRecords(query));
        return result;
    }

    /** 流水号关联在线请求、授权阶段、慢语句与变更字段，不跨越历史表权限。 */
    public LogInspectVo<LogTraceVo> trace(LogInspectQueryDto query) {
        String id = query.getTrace();
        if (id == null || !id.matches("[a-zA-Z0-9._:-]{1,100}")) {
            throw new IllegalArgumentException("请填写正确的流水号");
        }
        LogInspectVo<LogTraceVo> result = new LogInspectVo<>();
        List<LogTraceVo> rows = new ArrayList<>();
        LogRequestStage stage = logRequestStageMapper.selectById(id);
        if (stage != null) {
            Long[] times = {stage.getReceived(), stage.getAuthenticated(), stage.getAuthorized(), stage.getHandled()};
            String[] labels = {"接收请求", "完成认证", "访问放行", "业务执行结束"};
            int index = 0;
            for (String name : Arrays.asList("RECEIVED","AUTHENTICATED","AUTHORIZED","HANDLED")) {
                String title = labels[index++];
                if (times[index - 1] != null) {
                    rows.add(event(((Number) times[index - 1]).longValue(), title, "HANDLED".equals(name)
                            ? "SQL " + stage.getSqlCount() + " 次，累计 " + stage.getSqlMs() + " ms，重复模板 " + stage.getRepeated() + " 次" : ""));
                }
            }
        }
        rows.addAll(logMapper.selectTrace(id));
        rows.addAll(logSqlSampleMapper.selectTrace(id));
        rows.addAll(logChangeMapper.selectTrace(id));
        rows.sort(Comparator.comparingLong(LogTraceVo::getStamp));
        result.setRows(rows);
        result.setTotal(rows.size());
        return result;
    }

    /** 构造单个阶段的展示信息。 */
    private LogTraceVo event(long stamp, String title, String detail) {
        LogTraceVo row = new LogTraceVo();
        row.setStamp(stamp);
        row.setTitle(title);
        row.setDetail(detail);
        return row;
    }
}
