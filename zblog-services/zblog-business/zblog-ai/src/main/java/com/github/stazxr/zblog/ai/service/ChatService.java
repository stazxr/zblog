package com.github.stazxr.zblog.ai.service;

import com.github.stazxr.zblog.ai.domain.dto.ChatDto;
import java.io.IOException;

public interface ChatService {
    void stream(ChatDto dto, Listener listener) throws IOException;

    interface Listener {
        void send(String event, String text) throws IOException;
    }
}
