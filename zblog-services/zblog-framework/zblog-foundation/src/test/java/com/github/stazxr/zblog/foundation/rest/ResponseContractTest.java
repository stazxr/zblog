package com.github.stazxr.zblog.foundation.rest;

import com.github.stazxr.zblog.foundation.rest.advice.ExceptionAdvice;
import com.github.stazxr.zblog.foundation.rest.advice.ResultAdvice;
import com.github.stazxr.zblog.foundation.rest.autoconfigure.properties.RestProperties;
import com.github.stazxr.zblog.foundation.validation.ValidatorExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 使用 MVC 的实际消息转换器验证响应契约。 */
class ResponseContractTest {
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new Endpoints())
            .setControllerAdvice(new ResultAdvice(new RestProperties()), new ValidatorExceptionHandler(),
                    new ExceptionAdvice()).build();

    @RestController
    static class Endpoints {
        @GetMapping("/text")
        public String text() { return "中文"; }

        @GetMapping("/flag")
        public boolean flag() { return false; }

        @GetMapping("/empty")
        public void empty() {}

        @ResponseStatus(HttpStatus.NO_CONTENT)
        @GetMapping("/none")
        public void none() {}

        @IgnoreResult
        @GetMapping("/raw")
        public String raw() { return "ok"; }

        @GetMapping("/file")
        public byte[] file() { return new byte[]{1, 2, 3}; }

        @GetMapping("/error")
        public Map<String, Object> error(@RequestParam(value = "s", required = false) String status) {
            return status == null ? Collections.emptyMap() : Collections.singletonMap("status", status);
        }

        @PostMapping(value = "/submit", consumes = "application/json")
        public void submit(@RequestBody Map<String, String> body) {}
    }

    @Test
    void wrapsTextBooleanAndVoid() throws Exception {
        mvc.perform(get("/text")).andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.data").value("中文"));
        mvc.perform(get("/flag")).andExpect(jsonPath("$.data").value(false));
        mvc.perform(get("/empty")).andExpect(jsonPath("$.code").value(Result.SUCCESS_CODE));
    }

    @Test
    void preservesRawAndNoContent() throws Exception {
        mvc.perform(get("/file")).andExpect(content().bytes(new byte[]{1, 2, 3}));
        mvc.perform(get("/raw")).andExpect(content().string("ok"));
        mvc.perform(get("/none")).andExpect(status().isNoContent()).andExpect(content().string(""));
    }

    @Test
    void handlesMissingAndStringStatus() throws Exception {
        mvc.perform(get("/error")).andExpect(jsonPath("$.code").isNotEmpty());
        mvc.perform(get("/error?s=404")).andExpect(jsonPath("$.status").value("404"));
    }

    @Test
    void preservesProtocolErrors() throws Exception {
        mvc.perform(get("/submit")).andExpect(status().isMethodNotAllowed()).andExpect(header().string("Allow", "POST"));
        mvc.perform(post("/submit").contentType("text/plain").content("x")).andExpect(status().isUnsupportedMediaType());
        mvc.perform(post("/submit").contentType("application/json").content("{")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("EVALIA002"));
    }
}
