package com.github.stazxr.zblog.ops.domain.vo;

import lombok.Data;
import lombok.Value;
import java.util.List;

public class CenterVo {
    @Data public static class Asset {
        private String id, name, url, mime, health, checked, created, trash, md5;
        private long bytes, refs, copies;
        private boolean eligible;
    }
    @Data public static class Stats {
        private long files, bytes, unused, trash;
    }
    @Value public static class Resources {
        Stats stats;
        List<Asset> items;
    }
    @Data public static class Entry {
        private String id, kind, target, result, detail, created, operator;
        private Integer retries;
    }
    @Data public static class Seo {
        private String id, title, slug, seoTitle, seoKeywords, seoDescription, revision, summary;
        private int status;
    }
    @Data public static class Job {
        private Long id, articleId;
        private Integer version;
    }
}
