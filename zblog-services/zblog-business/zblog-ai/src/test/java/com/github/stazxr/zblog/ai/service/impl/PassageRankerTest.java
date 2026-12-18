package com.github.stazxr.zblog.ai.service.impl;

import com.github.stazxr.zblog.ai.domain.vo.SourceVo;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;

public class PassageRankerTest {
    @Test
    public void findsEnglishSynonymAndPreservesMarkdownLine() {
        PassageRanker ranker = new PassageRanker("如何解决缓存问题？");
        assertTrue(ranker.terms().contains("cache"));
        SourceVo source = new SourceVo();
        source.setKind("article");
        source.setContent("# Intro\r\n\r\nfirst\r\n\r\n## Redis\r\n\r\nread cache");
        assertTrue(ranker.rank(source) > 0);
        assertEquals(Integer.valueOf(7), source.getLine());
        assertEquals("Redis", source.getHeading());
        assertEquals("read cache", source.getExcerpt());
    }

    @Test
    public void skipsHeadingsInsideFencedCode() {
        SourceVo source = new SourceVo();
        source.setKind("article");
        source.setContent("# 示例\n\n~~~bash\n# comment\necho hello\n~~~");
        new PassageRanker("hello").rank(source);
        assertEquals("示例", source.getHeading());
        assertEquals(Integer.valueOf(3), source.getLine());
    }

    @Test
    public void boundedSampleIncludesLastParagraph() {
        String body = String.join("", Collections.nCopies(1200, "测试段落内容\n\n")) + "全文结论";
        String result = new PassageRanker("").summarize(body);
        assertTrue(result.contains("全文结论"));
        assertTrue(result.length() <= 6000);
    }

    @Test
    public void limitsQueryAndDoesNotSplitEmoji() {
        assertTrue(new PassageRanker("登录 缓存 鉴权 索引 数据库 并发 死锁").terms().size() <= 10);
        assertEquals("a…", PassageRanker.clip("a🐈b", 2));
    }
}
