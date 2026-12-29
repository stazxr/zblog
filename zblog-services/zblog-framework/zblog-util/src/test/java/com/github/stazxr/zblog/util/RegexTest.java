package com.github.stazxr.zblog.util;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RegexTest {
    @Test
    void matchesInInputOrder() {
        assertEquals(Arrays.asList("12", "345"), RegexUtils.findGroup("a12b345", "[0-9]+"));
        assertTrue(RegexUtils.findGroup("abc", "[0-9]+").isEmpty());
    }
}
