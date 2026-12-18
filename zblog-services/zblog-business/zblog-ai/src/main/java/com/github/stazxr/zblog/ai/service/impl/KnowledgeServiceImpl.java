package com.github.stazxr.zblog.ai.service.impl;

import com.github.stazxr.zblog.ai.domain.vo.SourceVo;
import com.github.stazxr.zblog.ai.mapper.KnowledgeMapper;
import com.github.stazxr.zblog.ai.service.KnowledgeService;
import com.github.stazxr.zblog.ai.service.AssistantAdminService;
import com.github.stazxr.zblog.ai.domain.dto.AssistantPolicyDto.Knowledge;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgeServiceImpl implements KnowledgeService {
    private final KnowledgeMapper mapper;
    private final AssistantAdminService admin;

    @Override
    public SourceVo article(String id) {
        return id != null && id.matches("[1-9][0-9]{0,18}") ? mapper.article(id) : null;
    }

    @Override
    public List<SourceVo> retrieve(String question, String articleId) {
        if (articleId != null) {
            SourceVo source = article(articleId);
            if (source == null) return Collections.emptyList();
            source.setContent(new PassageRanker("").summarize(source.getContent()));
            return Collections.singletonList(source);
        }
        String query = question.trim().replaceFirst("^@小隅", "");
        PassageRanker ranker = new PassageRanker(query);
        if (ranker.terms().isEmpty()) return Collections.emptyList();
        Knowledge policy = admin.read(Knowledge.class);
        List<SourceVo> results = new ArrayList<>();
        Map<SourceVo, Integer> scores = new IdentityHashMap<>();
        for (SourceVo candidate : mapper.search(ranker.terms(), policy)) {
            // Only fetch full text for shortlisted articles, rechecking publication and access.
            SourceVo item = "article".equals(candidate.getKind()) ? article(candidate.getId()) : candidate;
            if (item == null) continue;
            int score = ranker.rank(item);
            if (score <= 0) continue;
            scores.put(item, score);
            results.add(item);
        }
        results.sort(Comparator.comparingInt((SourceVo item) -> scores.get(item)).reversed());
        return results.subList(0, Math.min(results.size(), policy.getLimit()));
    }
}
