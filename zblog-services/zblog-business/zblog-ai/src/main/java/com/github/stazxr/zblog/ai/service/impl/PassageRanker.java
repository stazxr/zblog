package com.github.stazxr.zblog.ai.service.impl;

import com.github.stazxr.zblog.ai.domain.vo.SourceVo;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** 在当前发布版本上按 Markdown 段落检索。行号与 markdown-it 的 token.map 对齐。 */
final class PassageRanker {
    private static final String[] CONCEPTS = {
        "登录 登陆 登入 login", "认证 鉴权 authentication", "权限 授权 authorization",
        "缓存 cache", "数据库 database", "索引 index", "慢查询 慢SQL 查询优化",
        "并发 多线程 concurrency", "死锁 deadlock", "事务 transaction", "消息队列 mq",
        "容器 docker", "部署 发布上线 deployment", "异常 报错 exception",
        "向量化 embedding 文本嵌入", "大模型 llm", "知识库 rag 检索增强",
        "垃圾回收 gc", "限流 rate-limit", "单点登录 sso", "令牌 token", "分页 pagination"
    };
    private static final Pattern WORD = Pattern.compile("[a-z0-9][a-z0-9+#._-]+|[\\p{IsHan}]{2,}");
    private static final Pattern SPLIT = Pattern.compile("如何|怎样|怎么|为什么|什么是|介绍一下|解决|配置一下|请问|关于|相关|推荐|有哪些|有没有|文章|博客|教程|问题|方法|以及|[的和与在了呢吗，。？、：]");
    private static final int SIZE = 900;
    private final List<String> terms = new ArrayList<>();
    private final Set<String> primary = new LinkedHashSet<>();

    PassageRanker(String text) {
        String query = text.toLowerCase(Locale.ROOT).trim();
        Matcher matcher = WORD.matcher(SPLIT.matcher(query).replaceAll(" "));
        while (matcher.find() && primary.size() < 5) primary.add(matcher.group());
        // Unsegmented Chinese questions may contain a topic plus a verb.
        for (String term : new ArrayList<>(primary)) {
            if (term.length() >= 4 && term.matches("[\\p{IsHan}]+")) {
                primary.add(term.substring(0, 2));
                primary.add(term.substring(term.length() - 2));
            }
        }
        Set<String> extra = new LinkedHashSet<>();
        for (String group : CONCEPTS) {
            String[] words = group.toLowerCase(Locale.ROOT).split(" ");
            for (String word : words) {
                if (primary.contains(word) || (word.charAt(0) > 127 && query.contains(word))) {
                    primary.add(word);
                    Collections.addAll(extra, words);
                    break;
                }
            }
        }
        Set<String> expanded = new LinkedHashSet<>(primary);
        expanded.addAll(extra);
        for (String term : expanded) {
            if (terms.size() == 10) break;
            terms.add(term);
        }
    }

    List<String> terms() {
        return terms;
    }

    private int relevance(String value) {
        if (value == null) return 0;
        String text = value.toLowerCase(Locale.ROOT);
        int score = 0;
        for (String term : terms) {
            if (text.contains(term)) score += primary.contains(term) ? 5 : 2;
        }
        return score;
    }

    private static final class Passage {
        final int line;
        final String text;
        final String heading;
        int score;

        Passage(int line, String text, String heading) {
            this.line = line;
            this.text = text;
            this.heading = heading;
        }
    }

    private List<Passage> split(String raw) {
        List<Passage> parts = new ArrayList<>();
        String[] lines = raw.replace("\r\n", "\n").replace('\r','\n').split("\n");
        String heading = "";
        String fence = "";
        StringBuilder block = new StringBuilder();
        int first = 1;
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            String trimmed = line.trim();
            boolean title = fence.isEmpty() && trimmed.matches("#{1,6}\\s+.+");
            boolean boundary = title || (fence.isEmpty() && trimmed.isEmpty());
            if (block.length() > 0 && (boundary || block.length() + line.length() > SIZE)) {
                parts.add(new Passage(first, block.toString().trim(), heading));
                block.setLength(0);
            }
            if (title) heading = trimmed.replaceFirst("^#+\\s+", "");
            if (trimmed.startsWith("\u0060\u0060\u0060") || trimmed.startsWith("~~~")) {
                if (fence.isEmpty()) fence = trimmed.substring(0, 3);
                else if (trimmed.startsWith(fence)) fence = "";
            }
            if (trimmed.isEmpty() && block.length() == 0) continue;
            int start = 0;
            while (line.length() - start > SIZE) {
                int end = start + SIZE;
                if (Character.isHighSurrogate(line.charAt(end - 1))) end--;
                parts.add(new Passage(i + 1, line.substring(start, end), heading));
                start = end;
            }
            if (block.length() == 0) first = i + 1;
            block.append(line.substring(start)).append('\n');
        }
        if (block.length() > 0) parts.add(new Passage(first, block.toString().trim(), heading));
        return parts;
    }

    int rank(SourceVo source) {
        int score = 3 * relevance(source.getTitle()) + relevance(source.getSummary());
        if (source.getContent() == null || source.getContent().isEmpty()) return score;
        List<Passage> parts = split(source.getContent());
        for (Passage part : parts) part.score = relevance(part.text) * 3 + relevance(part.heading);
        parts.sort(Comparator.comparingInt((Passage part) -> part.score).reversed());
        if (parts.isEmpty()) return score;
        Passage best = parts.get(0);
        if ("article".equals(source.getKind())) {
            source.setLine(best.line);
            source.setHeading(clip(best.heading, 80));
        }
        source.setExcerpt(clip(best.text, 180));
        StringBuilder context = new StringBuilder();
        for (Passage part : parts) {
            String prefix = part.heading.isEmpty() ? "" : clip(part.heading, 80) + "\n";
            if (context.length() + part.text.length() + prefix.length() > 1900) continue;
            if (context.length() > 0 && part.score == 0 && best.score > 0) break;
            context.append(prefix).append(part.text).append("\n\n");
            if (context.length() >= 1700) break;
        }
        source.setContent(context.toString());
        return score + best.score;
    }

    static String clip(String text, int length) {
        if (text.length() <= length) return text;
        int end = Character.isHighSurrogate(text.charAt(length - 1)) ? length - 1 : length;
        return text.substring(0, end) + "…";
    }

    String summarize(String content) {
        if (content.length() <= 6000) return content;
        List<Passage> parts = split(content);
        StringBuilder sample = new StringBuilder();
        int count = Math.min(10, parts.size());
        for (int i = 0; i < count; i++) {
            int index = (int) Math.round(i * (parts.size() - 1.0) / Math.max(1, count - 1));
            Passage part = parts.get(index);
            sample.append(clip(part.heading, 60)).append('\n').append(clip(part.text, 520)).append("\n…\n");
        }
        return sample.toString();
    }
}
