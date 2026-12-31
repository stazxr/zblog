package com.github.stazxr.zblog.governance.operations;

import com.github.stazxr.zblog.policy.api.PolicyValues;

import com.github.stazxr.zblog.policy.api.PolicyApi;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.stazxr.zblog.governance.mapper.OpsRunMapper;
import com.github.stazxr.zblog.user.api.LoginLogApi;
import com.github.stazxr.zblog.log.autoconfigure.properties.LogProperties;
import com.github.stazxr.zblog.governance.domain.dto.LogCleanupDto;
import com.github.stazxr.zblog.governance.domain.dto.LogPolicyDto;
import com.github.stazxr.zblog.log.domain.vo.LogChangeVo;
import com.github.stazxr.zblog.governance.domain.vo.LogOverviewVo;
import com.github.stazxr.zblog.governance.domain.vo.LogSettingsVo;
import com.github.stazxr.zblog.log.mapper.LogMapper;
import com.github.stazxr.zblog.log.mapper.LogStatisticsMinuteMapper;
import com.github.stazxr.zblog.log.service.AsyncLogService;
import com.github.stazxr.zblog.log.service.LogArchiver;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 日志中心配置、运行概览及按月维护任务。 */
@Component
public class LogMaintenance {
    private static final ObjectMapper JSON = new ObjectMapper();
    private final LogStatisticsMinuteMapper logStatisticsMinuteMapper;
    private final LogMapper logMapper;
    private final LoginLogApi loginLogs;
    private final OpsRunMapper opsRunMapper;
    private final SqlSessionFactory sqlSessionFactory;
    private final LogArchiver logArchiver;
    private final PolicyApi policies;
    private final LogProperties properties;
    private final AsyncLogService writer;

    /** 注入日志策略、统计与持久化依赖。 */
    public LogMaintenance(LogStatisticsMinuteMapper logStatisticsMinuteMapper,
            LogMapper logMapper,
            LoginLogApi loginLogs,
            OpsRunMapper opsRunMapper,
            SqlSessionFactory sqlSessionFactory,
            LogArchiver logArchiver, PolicyApi policies, LogProperties properties, AsyncLogService writer) {
        this.logStatisticsMinuteMapper = logStatisticsMinuteMapper;
        this.logMapper = logMapper;
        this.loginLogs = loginLogs;
        this.opsRunMapper = opsRunMapper;
        this.sqlSessionFactory = sqlSessionFactory;
        this.logArchiver = logArchiver;
        this.policies = policies;
        this.properties = properties;
        this.writer = writer;
    }

    /** @return 带版本号的完整配置 */
    public Map<String, Integer> settings() {
        return validate(policies.read("logs"));
    }

    /**
     * @param input 前端提交或数据库读取的配置
     * @return 仅包含已登记且范围合法的整数选项
     */
    private Map<String, Integer> validate(ObjectNode input) {
        Map<String, Integer> values = new LinkedHashMap<>();
        values.put("version", input.path("version").asInt());
        option(input, values, "interfaces", 1, 0, 1);
        option(input, values, "operations", 1, 0, 1);
        option(input, values, "params", properties.isRecordParam() ? 1 : 0, 0, 1);
        option(input, values, "results", properties.isRecordResult() ? 1 : 0, 0, 1);
        option(input, values, "stack", 1, 0, 1);
        option(input, values, "sample", 100, 0, 100);
        option(input, values, "slow", 1000, 1, 600000);
        option(input, values, "paramLimit", Math.min(16383, Math.max(100, properties.getMaxParamLength())), 100, 16383);
        option(input, values, "resultLimit", Math.min(16383, Math.max(100, properties.getMaxResultLength())), 100, 16383);
        option(input, values, "stackLimit", 16000, 100, 16383);
        option(input, values, "normalDays", 30, 1, 3650);
        option(input, values, "errorDays", 90, 1, 3650);
        option(input, values, "slowDays", 90, 1, 3650);
        option(input, values, "loginDays", 180, 1, 3650);
        option(input, values, "auditDays", 365, 1, 3650);
        option(input, values, "partition", 0, 0, 1);
        option(input, values, "sqlEnabled", 1, 0, 1);
        option(input, values, "sqlSlow", 500, 1, 600000);
        option(input, values, "fileDays", 0, 0, 3650);
        option(input, values, "retryMiB", 512, 1, 8192);
        option(input, values, "reserveMiB", 256, 1, 65536);
        option(input, values, "metricDays", 90, 30, 3650);
        option(input, values, "archive", 0, 0, 1);
        option(input, values, "clean", 0, 0, 1);
        return values;
    }

    /** 校验单个配置项，缺失时使用默认值。 */
    private void option(ObjectNode input, Map<String, Integer> values, String key, int fallback, int min, int max) {
        if (input.has(key) && !input.get(key).isInt()) {
            throw new IllegalArgumentException("配置必须为整数 " + key);
        }
        int value = input.path(key).asInt(fallback);
        if (value < min || value > max) {
            throw new IllegalArgumentException("配置超出范围 " + key);
        }
        values.put(key, value);
    }

    /** 每个节点定期同步已提交的配置，避免每次请求访问配置表。 */
    @Scheduled(fixedDelay = 15000)
    public void refresh() {
        Map<String, Integer> values = settings();
        if (values.get("version") > 0) {
            properties.setPolicy(values);
        }
    }

    /**
     * @param dto 日志策略及原始版本号
     * @return 乐观锁更新后的版本号
     */
    @Transactional
    public LogChangeVo save(LogPolicyDto dto) {
        ObjectNode input = JSON.valueToTree(dto);
        Map<String, Integer> values = validate(input);
        int version = values.remove("version");
        ObjectNode data = PolicyValues.object();
        values.forEach((key, value) -> data.put(key, value.intValue()));
        return JSON.convertValue(policies.update("logs", data, version), LogChangeVo.class);
    }

    /** @return 指定时段已采集请求的汇总、趋势及排行 */
    public LogOverviewVo overview(Integer range) {
        int days = Arrays.asList(7, 30).contains(range) ? range : 1;
        int offset = days - 1;
        LogOverviewVo result = new LogOverviewVo();
        result.setSummary(logStatisticsMinuteMapper.summary(offset));
        result.setTrend(logStatisticsMinuteMapper.trend(offset));
        result.setPopular(logStatisticsMinuteMapper.ranking(offset, false));
        result.setSlow(logStatisticsMinuteMapper.ranking(offset, true));
        result.setRecent(logMapper.recentFailures(offset));
        return result;
    }

    /** @return 当前节点写入状态、分区估算行数和按已保存策略计算的到期数量 */
    public LogSettingsVo inspect() {
        Map<String, Object> data = new LinkedHashMap<>();
        Map<String, Integer> values = settings();
        data.put("settings", values);
        data.put("writer", writer.metrics());
        data.put("partitions", logMapper.partitions());
        data.put("expiredLogs", logMapper.countExpired(values));
        data.put("expiredLogin", loginLogs.countExpired(values));
        return JSON.convertValue(data, LogSettingsVo.class);
    }

    /** 凌晨维护，使用同一数据库连接获取和释放互斥锁。 */
    @Scheduled(cron = "0 15 3 * * ?")
    public void maintain() {
        Map<String, Integer> values = settings();
        if (values.get("clean") == 0 && values.get("partition") == 0) {
            return;
        }
        execute(values, 100);
    }

    /**
     * 手动模式只清理一批，不执行分区变更。
     * @param input 管理端预览的版本号
     * @return 本次实际归档数量
     */
    public LogChangeVo cleanup(LogCleanupDto input) {
        Map<String, Integer> values = settings();
        if (!values.get("version").equals(input.getVersion()) || values.get("version") == 0) {
            throw new IllegalArgumentException("请先保存策略并重新预览");
        }
        values.put("partition", 0);
        values.put("clean", 1);
        LogChangeVo result = new LogChangeVo();
        result.setRemoved(execute(values, 1));
        return result;
    }

    /**
     * @param values 已验证的策略
     * @param batches 每张表的最大批次数
     * @return 实际清理数量
     */
    private int execute(Map<String, Integer> values, int batches) {
        try {
            Integer count = null;
            try (SqlSession session = sqlSessionFactory.openSession(true)) {
                LogMapper lock = session.getMapper(LogMapper.class);
                if (Integer.valueOf(1).equals(lock.acquireMaintenance())) {
                    try {
                        if (values.get("partition") == 1) {
                            preparePartitions(lock);
                        }
                        count = 0;
                        if (values.get("clean") == 1) {
                            for (boolean login : new boolean[]{false, true}) {
                                for (int batch = 0; batch < batches; batch++) {
                                    int rows = logArchiver.moveExpired(login, values);
                                    count += rows;
                                    if (rows < 1000) {
                                        break;
                                    }
                                }
                            }
                        }
                    } finally {
                        lock.releaseMaintenance();
                    }
                }
            }
            if (count == null && batches == 1) {
                throw new IllegalStateException("已有日志维护任务正在运行");
            }
            if (count != null) {
                opsRunMapper.recordMaintenance("成功", "日志维护，归档 " + count + " 条");
            }
            return count == null ? 0 : count;
        } catch (RuntimeException ex) {
            opsRunMapper.recordMaintenance("失败", ex.getClass().getSimpleName());
            throw ex;
        }
    }

    /**
     * 从末尾月分区向后补齐到未来第三个月，保留兜底分区内全部记录。
     * @param statement 持有维护锁的数据库会话
     */
    private void preparePartitions(LogMapper statement) {
        LocalDate end = statement.partitionEnd();
        if (end == null) {
            throw new IllegalStateException("未找到日志月分区");
        }
        YearMonth next = YearMonth.from(end);
        while (!next.isAfter(YearMonth.now().plusMonths(3))) {
            statement.extendPartition(next.atDay(1));
            next = next.plusMonths(1);
        }
    }
}
