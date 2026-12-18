package com.github.stazxr.zblog.ai.service;

import com.github.stazxr.zblog.ai.domain.vo.ConversationVo;
import com.github.stazxr.zblog.ai.domain.vo.UsageVo;
import java.util.List;

public interface ConversationService {
    List<ConversationVo> sessions();
    List<ConversationVo> turns(String sessionId);
    boolean delete(String sessionId);
    String memory();
    boolean remember(String preference);
    List<UsageVo> usage();
}
