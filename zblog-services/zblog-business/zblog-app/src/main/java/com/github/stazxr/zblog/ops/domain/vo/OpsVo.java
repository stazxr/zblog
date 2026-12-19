package com.github.stazxr.zblog.ops.domain.vo;

import lombok.Data;
import lombok.Value;
import java.util.List;

public class OpsVo {
    @Data
    public static class Notice {
        private String id;
        private String kind;
        private String title;
        private String content;
        private String created;
        private boolean seen;
    }

    @Value
    public static class Inbox {
        List<Notice> items;
        long unread;
    }

    @Data
    public static class Block {
        private String ip;
        private String reason;
        private String created;
        private String expires;
    }

    @Data
    public static class Rule {
        private boolean enabled;
        private int seconds = 60;
        private int requests = 120;
        private int revision;
    }

    @Value
    public static class Access {
        Rule rule;
        List<Block> items;
        long denied;
        long throttled;
        long degraded;
    }

    @Data
    public static class Backup {
        private String id;
        private String status;
        private String filename;
        private String created;
        private String ended;
        private String detail;
        private long bytes;
        private String sha256;
    }

    @Value
    public static class Backups {
        List<Backup> items;
        boolean ready;
        boolean running;
        String cron;
    }

    @Value
    public static class Check {
        String name;
        String status;
        String detail;
        long elapsed;
    }
}
