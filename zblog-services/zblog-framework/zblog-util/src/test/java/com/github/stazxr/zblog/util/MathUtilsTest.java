package com.github.stazxr.zblog.util;

import com.github.stazxr.zblog.util.math.MathUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MathUtilsTest {
    @Test
    void positiveIntegerRequiresRepresentablePositiveValue() {
        assertTrue(MathUtils.isPositiveInteger("42"));
        for (String value : new String[]{"0", "-1", "1.5", "9223372036854775808"}) {
            assertFalse(MathUtils.isPositiveInteger(value));
        }
    }

    @Test
    void comparisonWithZeroBaselineHasNoPercentage() {
        assertEquals("-", MathUtils.calCompareData(0, 10, 1));
    }
}
