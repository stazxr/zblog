package com.github.stazxr.zblog.ai.service.impl;

import com.github.stazxr.zblog.ai.domain.dto.ChatDto;
import com.github.stazxr.zblog.ai.domain.vo.ConversationVo;
import com.github.stazxr.zblog.ai.domain.vo.UsageVo;
import com.github.stazxr.zblog.ai.mapper.ConversationMapper;
import com.github.stazxr.zblog.ai.service.ChatService;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** 对话持久化只接收服务端生成的完整回答。游客上下文由当前标签页提供。 */
@Slf4j
@Service
@Primary
@RequiredArgsConstructor
public class ConversationChatService implements ChatService {
    private final QwenChatServiceImpl qwen;
    private final ConversationMapper mapper;

    @Override
    public void stream(ChatDto dto, Listener listener) throws IOException {
        Long uid = SecurityUtils.isAuthenticated() ? SecurityUtils.getLoginId() : null;
        if (dto.getAccount() != null && !dto.getAccount().equals(uid == null ? "guest" : uid.toString())) {
            listener.send("error", "登录状态已变化，请刷新页面。");
            return;
        }
        if (uid != null && dto.getArticleDraft() == null && !prepare(uid, dto)) {
            listener.send("error", "会话已删除，请新建对话。");
            return;
        }
        UsageVo usage = new UsageVo();
        usage.setGuests(uid == null ? 1 : 0);
        ConversationVo turn = new ConversationVo();
        turn.setSessionId(dto.getSessionId() == null ? UUID.randomUUID().toString().replace("-", "") : dto.getSessionId());
        turn.setQuestion(dto.getQuestion());
        turn.setKnowledge(dto.isKnowledge());
        turn.setSources("[]");
        StringBuilder answer = new StringBuilder();
        try {
            qwen.stream(dto, (event, value) -> {
                switch (event) {
                    case "request":
                        usage.setDay(value);
                        usage.setRequests(1);
                        return;
                    case "usage":
                        String[] tokens = value.split(",");
                        usage.setInputTokens(Long.parseLong(tokens[0]));
                        usage.setOutputTokens(Long.parseLong(tokens[1]));
                        usage.setMetered(1);
                        return;
                    case "delta":
                        answer.append(value);
                        break;
                    case "sources":
                        turn.setSources(value);
                        break;
                    case "done":
                        usage.setSuccesses(1);
                        if (uid != null && dto.getArticleDraft() == null) {
                            turn.setAnswer(answer.toString());
                            if (mapper.append(uid, turn, dto.getSessionId() == null) != 1) {
                                listener.send("error", "会话已删除，本次回答未保存。");
                                return;
                            }
                            listener.send("session", turn.getSessionId());
                        }
                        break;
                    default:
                        break;
                }
                listener.send(event, value);
            });
        } finally {
            if (usage.getRequests() > 0) {
                try {
                    mapper.countUsage(usage);
                } catch (RuntimeException ex) {
                    log.warn("小隅用量统计写入失败，请检查 ai_usage_daily");
                }
            }
        }
    }

    private boolean prepare(Long uid, ChatDto dto) {
        List<ChatDto.Turn> history = new ArrayList<>();
        dto.setHistory(history);
        if (dto.getSessionId() != null) {
            List<ConversationVo> turns = mapper.recent(uid, dto.getSessionId());
            if (turns.isEmpty()) return false;
            for (ConversationVo row : turns) {
                if (row.isKnowledge()) continue;
                ChatDto.Turn turn = new ChatDto.Turn();
                turn.setQuestion(row.getQuestion());
                turn.setAnswer(row.getAnswer().substring(0, Math.min(1500, row.getAnswer().length())));
                history.add(0, turn);
            }
        }
        if (!dto.isKnowledge()) dto.setPreference(mapper.memory(uid));
        return true;
    }
}
