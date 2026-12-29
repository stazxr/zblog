package com.github.stazxr.zblog.log.util;

import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LogContentFormatterTest {
    @Test
    void hidesNestedSecretsAndOmitsOversizedSnapshots() {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("name", "editor");
        fields.put("headers", Collections.singletonMap("Authorization", "sensitive-value"));
        fields.put("api_key", "private-value");
        String json = LogContentFormatter.snapshot(fields, 1000);
        assertTrue(json.contains("editor"));
        assertFalse(json.contains("sensitive-value"));
        assertFalse(json.contains("private-value"));
        assertEquals("{\"omitted\":true}", LogContentFormatter.snapshot(fields, 4));
    }

    @Test
    void keepsExceptionTypeAndStackWithoutCredentials() {
        String message = "java.io.IOException: password=private-value\n    at test.TokenService.run(TokenService.java:5)";
        String text = LogContentFormatter.text(message, 1000);
        assertTrue(text.contains("java.io.IOException"));
        assertTrue(text.contains("TokenService.java:5"));
        assertFalse(text.contains("private-value"));
        assertEquals("abc", LogContentFormatter.text("abcdef", 3));
    }
}
