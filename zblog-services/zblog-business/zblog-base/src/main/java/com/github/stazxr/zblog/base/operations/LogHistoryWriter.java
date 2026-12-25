package com.github.stazxr.zblog.base.operations;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.stazxr.zblog.base.mapper.UserLoginLogMapper;
import com.github.stazxr.zblog.log.domain.entity.LogHistory;
import com.github.stazxr.zblog.log.mapper.LogArchiveManifestMapper;
import com.github.stazxr.zblog.log.mapper.LogHistoryMapper;
import com.github.stazxr.zblog.log.mapper.LogMapper;
import com.github.stazxr.zblog.log.service.LogArchiver;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

/** 列表手动删除复用到期迁移流程。 */
@Service
public class LogHistoryWriter implements LogArchiver {
    private final LogMapper logMapper;
    private final UserLoginLogMapper userLoginLogMapper;
    private final TransactionTemplate transaction;
    private final ObjectMapper mapper = new ObjectMapper();
    private final LogArchiveManifestMapper logArchiveManifestMapper;
    private final LogHistoryMapper logHistoryMapper;
    private final PolicyService policies;

    /** 注入归档策略和数据源。 */
    public LogHistoryWriter(LogMapper logMapper,
            UserLoginLogMapper userLoginLogMapper,
            PlatformTransactionManager platformTransactionManager,
            LogArchiveManifestMapper logArchiveManifestMapper,
            LogHistoryMapper logHistoryMapper, PolicyService policies) {
        this.logMapper = logMapper;
        this.userLoginLogMapper = userLoginLogMapper;
        this.transaction = new TransactionTemplate(platformTransactionManager);
        this.logArchiveManifestMapper = logArchiveManifestMapper;
        this.logHistoryMapper = logHistoryMapper;
        this.policies = policies;
    }


    /** 按数据库返回的复合主键读取在线日志。 */
    @Override
    public int move(List<String> ids) {
        if (ids.isEmpty()) {
            return 0;
        }
        List<LogHistory> keys = new ArrayList<>();
        for (String id : ids) {
            String[] parts = id.split(":");
            LogHistory key = new LogHistory();
            key.setSourceId(Long.valueOf(parts[0]));
            key.setSourceDay(LocalDate.parse(parts[1]));
            keys.add(key);
        }
        return archive("log", logMapper.selectForArchive(keys), policies.read("logs").path("archive").asInt() == 1);
    }

    /** 到期预览和实际迁移使用同一组筛选条件。 */
    @Override
    public int moveExpired(boolean login, Map<String, Integer> policy) {
        List<Map<String, String>> rows = login ? userLoginLogMapper.selectExpired(policy) : logMapper.selectExpired(policy);
        return archive(login ? "user_login_log" : "log", rows, policy.get("archive") == 1);
    }

    /** 先完成压缩校验，再为单批历史写入、清单登记和源记录删除开启短事务。 */
    private int archive(String table, List<Map<String, String>> rows, boolean file) {
        if (rows.isEmpty()) {
            return 0;
        }
        String name = table + "-" + System.currentTimeMillis() + "-" + rows.size() + "-" + UUID.randomUUID() + ".jsonl.gz";
        List<LogHistory> records = snapshots(table, rows);
        String digest;
        try {
            digest = file ? LogArchiveStore.backup(name, rows) : null;
        } catch (Exception ex) {
            throw new IllegalStateException("归档文件生成失败", ex);
        }
        return transaction.execute(status -> {
            insertBatches(records);
            if (file && logArchiveManifestMapper.registerFile(name, digest, LogArchiveStore.node()) != 1) {
                throw new IllegalStateException("归档清单登记失败");
            }
            int removed = "log".equals(table) ? logMapper.deleteArchived(records) : userLoginLogMapper.deleteArchived(records);
            if (removed != records.size()) {
                throw new IllegalStateException("归档期间记录发生变化");
            }
            return removed;
        });
    }

    /** 同时限制批次行数和内容长度，避免大字段拼出过大的单条语句。 */
    private void insertBatches(List<LogHistory> records) {
        int start = 0;
        while (start < records.size()) {
            int end = start;
            int chars = 0;
            do {
                chars += records.get(end++).getPayload().length();
            } while (end < records.size() && end - start < 100 && chars < 256 * 1024);
            if (logHistoryMapper.insertBatchRecords(records.subList(start, end)) != end - start) {
                throw new IllegalStateException("历史日志写入失败");
            }
            start = end;
        }
    }

    /** 仅跳过已存在的主键，其余异常使本次恢复整体回滚。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int restore(String table, List<Map<String, String>> rows) {
        int restored = 0;
        for (LogHistory record : snapshots(table, rows)) {
            try {
                restored += logHistoryMapper.insertHistory(record);
            } catch (DuplicateKeyException ignored) {
                // 重复恢复不覆盖已有历史。
            }
        }
        return restored;
    }

    /** 统一归档与恢复的时间字段及复合主键，保留两种源表各自的完整内容。 */
    private List<LogHistory> snapshots(String table, List<Map<String, String>> rows) {
        boolean log = "log".equals(table);
        List<LogHistory> records = new ArrayList<>();
        for (Map<String, String> row : rows) {
            LogHistory record = new LogHistory();
            record.setSourceTable(table);
            record.setSourceId(Long.valueOf(row.get("ID")));
            record.setEventTime(Timestamp.valueOf(row.get(log ? "EVENT_TIME" : "LOGIN_TIME")).toLocalDateTime());
            record.setSourceDay(log ? LocalDate.parse(row.get("CREATE_DATE")) : record.getEventTime().toLocalDate());
            record.setTraceId(row.get("TRACE_ID"));
            try {
                record.setPayload(mapper.writeValueAsString(row));
            } catch (java.io.IOException ex) {
                throw new IllegalStateException("历史快照序列化失败", ex);
            }
            records.add(record);
        }
        return records;
    }
}
