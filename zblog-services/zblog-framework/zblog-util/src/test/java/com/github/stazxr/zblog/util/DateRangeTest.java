package com.github.stazxr.zblog.util;

import com.github.stazxr.zblog.util.time.DateUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DateRangeTest {
    @Test
    void quartersIncludeBoundaryDates() throws Exception {
        assertArrayEquals(new String[]{"2024-01-01", "2024-03-31"}, DateUtils.getQuarterRange("2024", 1, "yyyy-MM-dd"));
        assertArrayEquals(new String[]{"2024-10-01", "2024-12-31"}, DateUtils.getQuarterRange("2024", 4, "yyyy-MM-dd"));
        assertArrayEquals(new String[]{"2024-04-01", "2024-06-30"}, DateUtils.getQuarterRange("2024", 2, "yyyy-MM-dd"));
        assertArrayEquals(new String[]{"2024-07-01", "2024-09-30"}, DateUtils.getQuarterRange("2024", 3, "yyyy-MM-dd"));
        assertThrows(IllegalArgumentException.class, () -> DateUtils.getQuarterRange("2024", 0));
        assertThrows(IllegalArgumentException.class, () -> DateUtils.getQuarterRange("2024", 5));
        assertEquals(1, DateUtils.getQuarterNum(DateUtils.parseDate("2024-02-29", "yyyy-MM-dd")));
    }
}
