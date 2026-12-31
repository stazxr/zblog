package com.github.stazxr.zblog.governance.operations;

import com.github.stazxr.zblog.governance.domain.vo.LogArchiveVo;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.CannedAccessControlList;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.stazxr.zblog.governance.mapper.OpsRunMapper;
import com.github.stazxr.zblog.governance.domain.dto.LogRecoverDto;
import com.github.stazxr.zblog.governance.domain.entity.LogArchiveManifest;
import com.github.stazxr.zblog.log.domain.vo.*;
import com.github.stazxr.zblog.governance.mapper.LogAlertEventMapper;
import com.github.stazxr.zblog.governance.mapper.LogArchiveManifestMapper;
import com.github.stazxr.zblog.governance.mapper.LogNodeMapper;
import com.github.stazxr.zblog.governance.mapper.LogNodeSampleMapper;
import com.github.stazxr.zblog.log.mapper.LogRequestStageMapper;
import com.github.stazxr.zblog.log.mapper.LogSqlSampleMapper;
import com.github.stazxr.zblog.log.mapper.LogStatisticsMinuteMapper;
import com.github.stazxr.zblog.log.service.AsyncLogService;
import com.github.stazxr.zblog.log.service.LogArchiver;
import com.github.stazxr.zblog.log.service.impl.*;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.zip.GZIPInputStream;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** 节点健康快照、文件校验、归档恢复与私有 OSS 备份。 */
@Component
public class LogLifecycle {
    private final LogNodeMapper logNodeMapper;
    private final LogNodeSampleMapper logNodeSampleMapper;
    private final LogArchiveManifestMapper logArchiveManifestMapper;
    private final OpsRunMapper opsRunMapper;
    private final LogAlertEventMapper logAlertEventMapper;
    private final LogStatisticsMinuteMapper logStatisticsMinuteMapper;
    private final LogSqlSampleMapper logSqlSampleMapper;
    private final LogRequestStageMapper logRequestStageMapper;
    private final LogArchiver logArchiver;
    private final AsyncLogService writer;
    private final LogRetryStore retries;
    private final LogTelemetry telemetry;
    private final LogMaintenance maintenance;
    private final ObjectMapper mapper = new ObjectMapper();
    private final String node = LogArchiveStore.node();
    private final String bucket = System.getenv("ZBLOG_LOG_OSS_BUCKET");
    private long previous;
    private long lastWritten;
    private long lastFailures;

    /** 复用现有日志维护策略和节点写入状态。 */
    public LogLifecycle(LogNodeMapper logNodeMapper,
            LogNodeSampleMapper logNodeSampleMapper,
            LogArchiveManifestMapper logArchiveManifestMapper,
            OpsRunMapper opsRunMapper,
            LogAlertEventMapper logAlertEventMapper,
            LogStatisticsMinuteMapper logStatisticsMinuteMapper,
            LogSqlSampleMapper logSqlSampleMapper,
            LogRequestStageMapper logRequestStageMapper,
            LogArchiver logArchiver, AsyncLogService writer, LogRetryStore retries, LogTelemetry telemetry, LogMaintenance maintenance) {
        this.logNodeMapper = logNodeMapper;
        this.logNodeSampleMapper = logNodeSampleMapper;
        this.logArchiveManifestMapper = logArchiveManifestMapper;
        this.opsRunMapper = opsRunMapper;
        this.logAlertEventMapper = logAlertEventMapper;
        this.logStatisticsMinuteMapper = logStatisticsMinuteMapper;
        this.logSqlSampleMapper = logSqlSampleMapper;
        this.logRequestStageMapper = logRequestStageMapper;
        this.logArchiver = logArchiver;
        this.writer = writer;
        this.retries = retries;
        this.telemetry = telemetry;
        this.maintenance = maintenance;
    }

    /** 集群按节点记录快照，丢弃量按相邻快照计算。 */
    @Scheduled(fixedDelay = 60000, initialDelay = 10000)
    public void heartbeat() throws IOException {
        Map<String, Number> values = writer.metrics();
        writer.appendMetrics(values);
        LogRetryVo status = retries.status();
        long dropped = values.get("dropped").longValue();
        values.put("dropDelta", dropped - previous);
        values.put("retry", status.getPending() + status.getManual());
        values.put("retryBytes", status.getBytes());
        values.put("telemetryLost", telemetry.lost());
        values.put("freeMiB", retries.freeMiB());
        values.put("archiveBytes", LogArchiveStore.list().stream().mapToLong(LogArchiveVo::getSize).sum());
        logNodeMapper.heartbeat(node, mapper.writeValueAsString(values));
        long written = values.get("written").longValue();
        long failed = values.get("failed").longValue();
        logNodeSampleMapper.insertSample(node, written - lastWritten, failed - lastFailures, dropped - previous);
        lastWritten = written;
        lastFailures = failed;
        previous = dropped;
    }

    /** 文件列表明确区分旧文件、已校验文件及异地副本。 */
    public List<LogArchiveVo> files() throws IOException {
        Map<String, String> states = new HashMap<>();
        logArchiveManifestMapper.localFiles(node).forEach(row -> states.put(row.getFileName(), row.getRemoteState()));
        List<LogArchiveVo> files = LogArchiveStore.list();
        for (LogArchiveVo file : files) {
            file.setNode(node);
            file.setRemote(states.getOrDefault(file.getName(), "UNKNOWN"));
        }
        return files;
    }

    /** 本地文件与全节点已同步的私有桶副本合并展示。 */
    public List<LogArchiveVo> catalog() throws IOException {
        List<LogArchiveVo> all = files();
        if (bucket != null && !bucket.isEmpty()) {
            Set<String> local = new HashSet<>();
            all.forEach(file -> local.add(file.getName()));
            logArchiveManifestMapper.remoteFiles().forEach(row -> {
                String name = row.getFileName();
                if (!local.contains(name)) {
                    LogArchiveVo file = new LogArchiveVo();
                    file.setName(name);
                    file.setTime(Long.parseLong(name.split("-")[1]));
                    file.setNode(row.getNodeId());
                    file.setRemote("REMOTE");
                    all.add(file);
                }
            });
        }
        all.sort(Comparator.comparingLong(LogArchiveVo::getTime).reversed());
        return all;
    }

    /** 仅按清单中的对象键获取已同步文件，校验成功后才允许恢复。 */
    private Path fetch(String name) throws Exception {
        LogArchiveManifest entry = logArchiveManifestMapper.remoteFile(name);
        if (entry == null) {
            throw new IOException("远程归档未登记");
        }
        OSS oss = client();
        try {
            Path temp = Files.createTempFile("zblog-restore", ".gz");
            try {
                String key = "logs/" + entry.getNodeId() + "/" + name;
                try (InputStream in = oss.getObject(bucket, key).getObjectContent()) {
                    Files.copy(in, temp, StandardCopyOption.REPLACE_EXISTING);
                }
                if (!LogArchiveStore.checksum(temp).equals(entry.getDigestHex())) {
                    throw new IOException("远程文件校验失败");
                }
                return temp;
            } catch (Exception ex) {
                Files.deleteIfExists(temp);
                throw ex;
            }
        } finally {
            oss.shutdown();
        }
    }

    /** 创建限定为私有存储桶的归档客户端。 */
    private OSS client() {
        String endpoint = System.getenv("ZBLOG_LOG_OSS_ENDPOINT");
        if (bucket == null || bucket.isEmpty() || endpoint == null || !endpoint.startsWith("https://")) {
            throw new IllegalArgumentException("归档 OSS 需配置私有桶及 HTTPS 地址");
        }
        OSS oss = new OSSClientBuilder().build(endpoint, System.getenv("ZBLOG_LOG_OSS_KEY"), System.getenv("ZBLOG_LOG_OSS_SECRET"));
        try {
            if (oss.getBucketAcl(bucket).getCannedACL() != CannedAccessControlList.Private) {
                throw new IllegalStateException("归档桶必须私有");
            }
            return oss;
        } catch (RuntimeException ex) {
            oss.shutdown();
            throw ex;
        }
    }

    /** 仅接受本节点有可信摘要的归档，未登记的旧文件只允许人工下载核对。 */
    public Path verify(String name) throws Exception {
        Path path = LogArchiveStore.locate(name);
        String hash = logArchiveManifestMapper.localDigest(name, node);
        if (hash == null || !hash.equals(LogArchiveStore.checksum(path))) {
            throw new IllegalArgumentException("归档未登记或文件校验不通过");
        }
        return path;
    }

    /** 校验后按原始事件日期恢复到独立历史表，不回灌在线日志。 */
    @Transactional(rollbackFor = Exception.class)
    public LogChangeVo restore(LogRecoverDto input) throws Exception {

        String table = input.getName().split("-")[0];
        LocalDate from = date(input.getStart(), LocalDate.MIN);
        LocalDate to = date(input.getEnd(), LocalDate.MAX);
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("日期范围错误");
        }
        List<Map<String, String>> rows = new ArrayList<>();
        Path path = input.getRemote() ? fetch(input.getName()) : verify(input.getName());
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new GZIPInputStream(Files.newInputStream(path)),
                java.nio.charset.StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Map<String, String> row = mapper.readValue(line, new TypeReference<Map<String, String>>() {});
                LocalDate day = LocalDate.parse(row.get("log".equals(table) ? "EVENT_TIME" : "LOGIN_TIME").substring(0, 10));
                if (!day.isBefore(from) && !day.isAfter(to)) {
                    rows.add(row);
                }
            }
        } finally {
            if (input.getRemote()) {
                Files.deleteIfExists(path);
            }
        }
        LogChangeVo result = new LogChangeVo();
        result.setRestored(logArchiver.restore(table, rows));
        result.setSkipped(rows.size() - result.getRestored());
        return result;
    }

    /** 解析可选日期。 */
    private LocalDate date(String text, LocalDate fallback) {
        return text == null || text.isEmpty() ? fallback : LocalDate.parse(text);
    }

    /** 定期清理诊断数据，历史表和远程副本不受文件保留天数影响。 */
    @Scheduled(cron = "0 40 4 * * ?")
    public void expire() throws IOException {
        Map<String, Integer> policy = maintenance.settings();
        int days = policy.get("metricDays");
        for (java.util.function.IntUnaryOperator delete : Arrays.<java.util.function.IntUnaryOperator>asList(
                logNodeSampleMapper::deleteExpired,
                logAlertEventMapper::deleteExpired,
                logStatisticsMinuteMapper::deleteExpired,
                logSqlSampleMapper::deleteExpired,
                logRequestStageMapper::deleteExpired)) {
            for (int i = 0; i < 100 && delete.applyAsInt(days) == 5000; i++) {
                // 分批提交，避免长时间锁表。
            }
        }
        int keep = policy.get("fileDays");
        if (keep > 0) {
            for (LogArchiveVo file : files()) {
                if (file.getTime() < System.currentTimeMillis() - keep * 86400000L && !"UNKNOWN".equals(file.getRemote())
                        && (bucket == null || "SYNCED".equals(file.getRemote()))) {
                    LogArchiveStore.remove(file.getName());
                }
            }
        }
    }

    /** 仅向独立私有桶同步，不使用公开的文章图片访问地址。 */
    @Scheduled(fixedDelay = 300000, initialDelay = 45000)
    public void sync() throws Exception {
        if (bucket == null || bucket.isEmpty()) {
            return;
        }
        OSS oss = client();
        try {
            int remaining = 20;
            for (LogArchiveVo file : files()) {
                if (!Arrays.asList("LOCAL","FAILED").contains(file.getRemote()) || remaining-- <= 0) {
                    continue;
                }
                String name = file.getName();
                try {
                    Path path = verify(name);
                    String key = "logs/" + node + "/" + name;
                    oss.putObject(bucket, key, path.toFile());
                    if (oss.getObjectMetadata(bucket, key).getContentLength() != Files.size(path)) {
                        throw new IOException("远程归档长度不符");
                    }
                    logArchiveManifestMapper.setRemoteState(name, "SYNCED");
                } catch (Exception ex) {
                    logArchiveManifestMapper.setRemoteState(name, "FAILED");
                    opsRunMapper.recordMaintenance("失败", "归档异地同步失败");
                }
            }
        } finally {
            oss.shutdown();
        }
    }
}
