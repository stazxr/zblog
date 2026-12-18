package com.github.stazxr.zblog.ai.service.impl;

import com.github.stazxr.zblog.ai.domain.dto.AskDto;
import com.github.stazxr.zblog.ai.domain.vo.AnswerVo;
import com.github.stazxr.zblog.ai.domain.vo.SourceVo;
import com.github.stazxr.zblog.ai.mapper.AssistantMapper;
import com.github.stazxr.zblog.ai.service.AssistantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssistantServiceImpl implements AssistantService {
    private final AssistantMapper assistantMapper;

    @Override
    public AnswerVo ask(AskDto dto) {
        String text = dto.getQuestion().trim().replaceFirst("^@小隅[，,：:\\s]*", "")
                .replaceFirst("[？?！!。\\s]+$", "");
        if (text.matches("你好|小隅|你是谁|你会什么|嗨|喵|")) {
            return new AnswerVo("喵，我是小隅。告诉我一个关键词，我来翻翻博客里的公开文章。", Collections.emptyList());
        }
        boolean hot = text.matches("(最热|热门|人气)(的)?(文章)?");
        boolean latest = text.matches("(最新|最近)(发布)?(的)?(文章|更新)?");
        String keyword = hot || latest ? "" : text
                .replaceFirst("^(请)?(帮我|给我)?(找找|找一下|找|搜索|推荐|有没有|有)?(几篇|一些)?(关于)?", "")
                .replaceFirst("(的)?(文章|博文|教程)(吗)?$", "").trim();
        if (!hot && !latest && keyword.isEmpty()) {
            return new AnswerVo("想看哪方面的文章呀？也可以试试“最新文章”。", Collections.emptyList());
        }
        List<SourceVo> sources = assistantMapper.selectPublicArticles(keyword, hot);
        if (sources.isEmpty()) {
            return new AnswerVo("没有找到匹配的公开文章，换个关键词试试吧。", sources);
        }
        String label = hot ? "按阅读量排好啦。" : latest ? "这些是最近发布的文章。" : "找到了这些相关文章。";
        return new AnswerVo(label + "点标题可以看摘要。", sources);
    }
}
