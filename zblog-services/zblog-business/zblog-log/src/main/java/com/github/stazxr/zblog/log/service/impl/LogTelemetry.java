package com.github.stazxr.zblog.log.service.impl;

import com.github.stazxr.zblog.log.autoconfigure.properties.LogProperties;
import com.github.stazxr.zblog.log.domain.entity.LogRequestStage;
import com.github.stazxr.zblog.log.domain.entity.LogSqlSample;
import com.github.stazxr.zblog.log.domain.entity.LogStatisticsMinute;
import com.github.stazxr.zblog.log.mapper.LogRequestStageMapper;
import com.github.stazxr.zblog.log.mapper.LogSqlSampleMapper;
import com.github.stazxr.zblog.log.mapper.LogStatisticsMinuteMapper;

import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.LongAdder;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.plugin.*;
import org.apache.ibatis.reflection.SystemMetaObject;
import org.apache.ibatis.session.ResultHandler;
import org.slf4j.MDC;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 在采样前按分钟汇总，慢 SQL 与阶段明细使用独立有界队列
 *
 * @author SunTao
 * @since 2026-12-25
 */
@Component
@Intercepts({
    @Signature(type = StatementHandler.class, method = "query", args = { Statement.class, ResultHandler.class }),
    @Signature(type = StatementHandler.class, method = "update", args = { Statement.class })
})
public class LogTelemetry implements Interceptor {
    private final ObjectProvider<LogStatisticsMinuteMapper> logStatisticsMinuteMapper;
    private final ObjectProvider<LogSqlSampleMapper> logSqlSampleMapper;
    private final ObjectProvider<LogRequestStageMapper> logRequestStageMapper;
    private final LogProperties properties;
    private final Map<String, LogStatisticsMinute> buckets = new LinkedHashMap<>();
    private final BlockingQueue<LogSqlSample> statements = new ArrayBlockingQueue<>(2048);
    private final BlockingQueue<LogRequestStage> stages = new ArrayBlockingQueue<>(8192);
    private final LongAdder lost = new LongAdder();

    /** 延迟获取 JDBC，避免初始化 MyBatis 时依赖数据源服务。 */
    public LogTelemetry(ObjectProvider<LogStatisticsMinuteMapper> logStatisticsMinuteMapper,
            ObjectProvider<LogSqlSampleMapper> logSqlSampleMapper,
            ObjectProvider<LogRequestStageMapper> logRequestStageMapper, LogProperties properties) {
        this.logStatisticsMinuteMapper = logStatisticsMinuteMapper;
        this.logSqlSampleMapper = logSqlSampleMapper;
        this.logRequestStageMapper = logRequestStageMapper;
        this.properties = properties;
    }

    /** 仅统计开启采集的业务请求，成功采样率不影响分母。 */
    public synchronized void count(LocalDateTime start, String code, String title, boolean op, boolean success, long ms) {
        LocalDateTime minute = start.withSecond(0).withNano(0);
        String key = minute + "/" + code;
        if (buckets.size() >= 10000 && !buckets.containsKey(key)) {
            lost.increment();
            return;
        }
        LogStatisticsMinute row = buckets.computeIfAbsent(key, k -> {
            LogStatisticsMinute value = new LogStatisticsMinute();
            value.setBucket(minute);
            value.setCode(code);
            value.setTitle(title);
            value.setCalls(0L);
            value.setErrors(0L);
            value.setOperations(0L);
            value.setTotalMs(0L);
            value.setSlowCount(0L);
            return value;
        });
        row.setCalls(row.getCalls() + 1);
        row.setErrors(row.getErrors() + (success ? 0 : 1));
        row.setOperations(row.getOperations() + (op ? 1 : 0));
        row.setTotalMs(row.getTotalMs() + ms);
        row.setSlowCount(row.getSlowCount() + (!op && ms >= properties.option("slow", 1000) ? 1 : 0));
    }

    /** 存下当前请求已经经历的阶段，匿名或无认证阶段保留空值。 */
    public void stage() {
        String trace = MDC.get("traceId");
        if (trace == null) {
            return;
        }
        LogRequestStage stage = new LogRequestStage();
        stage.setTraceId(trace);
        stage.setReceived(MDC.get("receivedAt") == null ? null : number("receivedAt"));
        stage.setAuthenticated(MDC.get("authenticatedAt") == null ? null : number("authenticatedAt"));
        stage.setAuthorized(MDC.get("authorizedAt") == null ? null : number("authorizedAt"));
        stage.setHandled(System.currentTimeMillis());
        stage.setSqlCount((int) number("sqlCount"));
        stage.setSqlMs(number("sqlMs"));
        stage.setRepeated((int) number("repeatSql"));
        if (!stages.offer(stage)) {
            lost.increment();
        }
    }

    /** @return 当前请求计数 */
    private long number(String name) {
        return MDC.get(name) == null ? 0 : Long.parseLong(MDC.get(name));
    }

    /** 只记录语句结构关键词及占位符，不记录绑定参数、注释、字面值或标识符。 */
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        String trace = MDC.get("traceId");
        if (trace == null || !properties.isEnabled() || properties.option("sqlEnabled", 1) == 0) {
            return invocation.proceed();
        }
        long start = System.nanoTime();
        boolean success = false;
        try {
            Object result = invocation.proceed();
            success = true;
            return result;
        } finally {
            try {
                long ms = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
                StatementHandler handler = (StatementHandler) invocation.getTarget();
                String sql = handler.getBoundSql().getSql();
                MDC.put("sqlCount", String.valueOf(number("sqlCount") + 1));
                MDC.put("sqlMs", String.valueOf(number("sqlMs") + ms));
                String key = "stmt." + Integer.toHexString(sql.hashCode());
                if (MDC.get(key) != null) {
                    MDC.put("repeatSql", String.valueOf(number("repeatSql") + 1));
                } else if (number("sqlCount") <= 128) {
                    MDC.put(key, "1");
                }
                if (!success || ms >= properties.option("sqlSlow", 500)) {
                    MappedStatement mapped = (MappedStatement) SystemMetaObject.forObject(com.baomidou.mybatisplus.core.toolkit.PluginUtils.realTarget(handler)).getValue("delegate.mappedStatement");
                    String template = sql.substring(0, Math.min(4096, sql.length())).toUpperCase(Locale.ROOT)
                            .replaceAll("[^A-Z(),?=<>* +]+", "?")
                            .replaceAll("\\b(?!(?:SELECT|INSERT|INTO|VALUES|DELETE|UPDATE|SET|FROM|WHERE|AND|OR|JOIN|LEFT|ON|ORDER|GROUP|BY|LIMIT|AS|COUNT|IN|IS|NULL|DESC|ASC)\\b)[A-Z]+", "?")
                            .replaceAll(" +", " ");
                    LogSqlSample sample = new LogSqlSample();
                    sample.setTraceId(trace);
                    sample.setMapperId(mapped.getId());
                    sample.setTemplate(template);
                    sample.setCostMs(ms);
                    sample.setSuccess(success ? 1 : 0);
                    sample.setEventTime(LocalDateTime.now());
                    if (!statements.offer(sample)) {
                        lost.increment();
                    }
                }
            } catch (RuntimeException ignored) {
                lost.increment();
            }
        }
    }

    /** @return 本节点遥测明细丢弃量 */
    public long lost() {
        return lost.sum();
    }

    /** 数据库写入不占用请求线程的汇总锁。 */
    @Scheduled(fixedDelay = 3000)
    public void flush() {
        List<LogStatisticsMinute> rows;
        synchronized (this) {
            rows = new ArrayList<>(buckets.values());
            buckets.clear();
        }
        for (int start = 0; start < rows.size(); start += 500) {
            List<LogStatisticsMinute> batch = rows.subList(start, Math.min(rows.size(), start + 500));
            try {
                logStatisticsMinuteMapper.getObject().insertSamples(batch);
            } catch (RuntimeException ex) {
                batch.forEach(row -> lost.add(row.getCalls()));
            }
        }
        drain(statements, batch -> logSqlSampleMapper.getObject().insertSamples(batch));
        drain(stages, batch -> logRequestStageMapper.getObject().insertSamples(batch));
    }

    /** 限制每次落库数量，避免数据库异常影响业务。 */
    private <T> void drain(BlockingQueue<T> source, java.util.function.Consumer<List<T>> insert) {
        List<T> batch = new ArrayList<>();
        if (source.drainTo(batch, 1000) > 0) {
            try {
                insert.accept(batch);
            } catch (RuntimeException ex) {
                lost.add(batch.size());
            }
        }
    }
}
