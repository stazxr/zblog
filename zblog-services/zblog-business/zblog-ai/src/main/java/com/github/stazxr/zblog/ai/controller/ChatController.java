package com.github.stazxr.zblog.ai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.stazxr.zblog.ai.domain.dto.ChatDto;
import com.github.stazxr.zblog.ai.service.ChatService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.rest.IgnoreResult;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.router.RouterLevel;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.io.PrintWriter;

@Api(tags = "小隅站内助手")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class ChatController {
    private final ChatService chatService;
    private final ObjectMapper json;

    @IgnoreResult
    @com.github.stazxr.zblog.log.annotation.IgnoreLog
    @PostMapping(value = "/chat", produces = "text/event-stream")
    @ApiOperation("小隅流式对话")
    @ApiVersion(BaseConst.ApiVersion.V_P_1_0_0)
    @Router(name = "小隅流式对话", code = "XIAOQ002", level = RouterLevel.OPEN)
    @RateLimit(count = 5, time = 60, enableApi = false, enableIp = true)
    public void chat(@Valid @RequestBody ChatDto dto, HttpServletResponse response) throws IOException {
        response.setContentType("text/event-stream;charset=UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.setHeader("X-Accel-Buffering", "no");
        PrintWriter writer = response.getWriter();
        ChatService.Listener listener = (event, text) -> {
            writer.write("event: " + event + "\ndata: " + json.writeValueAsString(text) + "\n\n");
            if (writer.checkError()) {
                throw new IOException("Client disconnected");
            }
        };
        try {
            chatService.stream(dto, listener);
        } catch (IOException e) {
            if (!writer.checkError()) {
                listener.send("error", "连接千问失败，请稍后再试。");
            }
        }
    }
}
