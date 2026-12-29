package com.github.stazxr.zblog.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UuidTest {
    @Test
    void identifiersHaveExpectedLength() {
        assertTrue(UuidUtils.genUuidStr().matches("[0-9a-fA-F]{32}"));
        assertEquals(8, UuidUtils.gen8BitUuidStr().length());
        assertEquals(16, UuidUtils.gen16BitUuidStr().length());
    }
}
