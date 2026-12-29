package com.github.stazxr.zblog.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ThrowableUtilsTest {
    @Test
    void stackTracePreservesTheCause() {
        Throwable cause = new IllegalArgumentException("missing field");
        String trace = ThrowableUtils.getStackTrace(new IllegalStateException("failed", cause));
        assertTrue(trace.contains("IllegalStateException: failed"));
        assertTrue(trace.contains("IllegalArgumentException: missing field"));
        assertEquals("", ThrowableUtils.getStackTrace(null));
    }
}
