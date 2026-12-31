package com.github.stazxr.zblog.governance.operations;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.stazxr.zblog.governance.domain.vo.LogArchiveVo;
import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.stream.*;
import java.util.zip.*;

/** 本节点到期日志归档，文件以 UTF-8 JSON Lines 保存，字段按数据库字符串导出。 */
public final class LogArchiveStore {
    private static final Path ROOT = Paths.get(System.getenv().getOrDefault("ZBLOG_LOG_ARCHIVE_DIR",
            System.getProperty("user.home") + "/.zblog/log-archive"));
    private static final ObjectMapper JSON = new ObjectMapper();

    private LogArchiveStore() {
    }

    /** 使用节点名隔离本机文件，集群部署时显式设置唯一标识。 */
    public static String node() {
        return System.getenv().getOrDefault("ZBLOG_LOG_NODE", System.getenv().getOrDefault("HOSTNAME",
                System.getenv().getOrDefault("COMPUTERNAME", "local")));
    }

    /** 压缩并回读校验归档副本。 */
    static String backup(String name, List<Map<String, String>> rows) throws Exception {
        Files.createDirectories(ROOT);
        Path temp = Files.createTempFile(ROOT, "logs", ".tmp");
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try {
            try (FileOutputStream file = new FileOutputStream(temp.toFile());
                 GZIPOutputStream zip = new GZIPOutputStream(file);
                 DigestOutputStream out = new DigestOutputStream(zip, digest)) {
                for (Map<String, String> row : rows) {
                    out.write(JSON.writeValueAsBytes(row));
                    out.write(10);
                }
                zip.finish();
                file.getFD().sync();
            }
            String hash = String.format("%064x", new java.math.BigInteger(1, digest.digest()));
            if (!hash.equals(checksum(temp))) {
                throw new IOException("归档校验失败");
            }
            Files.move(temp, ROOT.resolve(name), StandardCopyOption.ATOMIC_MOVE);
            return hash;
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /** 校验压缩流并计算原文摘要。 */
    static String checksum(Path path) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = new DigestInputStream(new GZIPInputStream(Files.newInputStream(path)), digest)) {
            byte[] buffer = new byte[8192];
            while (input.read(buffer) != -1) {
                // 读至流末尾以检查 GZIP 校验码。
            }
        }
        return String.format("%064x", new java.math.BigInteger(1, digest.digest()));
    }

    /** 仅允许访问归档目录内由本服务生成的普通文件。 */
    private static boolean valid(String name) {
        return name != null && name.matches("(log|user_login_log)-[0-9]{13}-[0-9]{1,4}-[a-f0-9-]{36}[.]jsonl[.]gz")
                && Files.isRegularFile(ROOT.resolve(name), LinkOption.NOFOLLOW_LINKS);
    }

    /** @return 按生成时间倒序排列的本节点归档 */
    public static synchronized List<LogArchiveVo> list() throws IOException {
        if (!Files.exists(ROOT)) {
            return Collections.emptyList();
        }
        try (Stream<Path> files = Files.list(ROOT)) {
            return files.map(p -> p.getFileName().toString()).filter(LogArchiveStore::valid).map(name -> {
                LogArchiveVo file = new LogArchiveVo();
                file.setName(name);
                file.setTime(Long.parseLong(name.split("-")[1]));
                file.setSize(ROOT.resolve(name).toFile().length());
                return file;
            }).sorted(Comparator.comparingLong(LogArchiveVo::getTime).reversed()).collect(Collectors.toList());
        }
    }

    /** 校验归档名并定位文件。 */
    public static Path locate(String name) {
        if (!valid(name)) {
            throw new IllegalArgumentException("归档文件不存在");
        }
        return ROOT.resolve(name);
    }

    /** 仅删除指定归档文件。 */
    public static synchronized void remove(String name) throws IOException {
        Files.delete(locate(name));
    }
}
