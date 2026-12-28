package com.github.stazxr.zblog.foundation.jexl;

import org.junit.jupiter.api.Test;
import com.github.stazxr.zblog.foundation.jexl.function.ListHandler;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ExpressionScopeTest {
    @Test
    void ranksAndNestedExpressionsPreservePrecisionAndOuterData() {
        List<Map<String, Object>> rows = Arrays.asList(
                Collections.singletonMap("n", "9007199254740993"),
                Collections.singletonMap("n", "9007199254740992")
        );
        try (ListHandler.Scope ignored = new ListHandler.Scope()) {
            ListHandler.setOriginData(rows);
            assertEquals(new BigDecimal("9007199254740992"), ListHandler.rank("n", "1"));
            assertEquals(new BigDecimal("9007199254740993"), ListHandler.rank("n", "2"));
            assertNull(ListHandler.rank("n", "3"));
            assertNull(ListHandler.rank("n", "-1"));
            assertEquals("3", ExpressionUtils.executeScript("List.sum('n')", Collections.singletonList(Collections.singletonMap("n", 3))));
            assertEquals(new BigDecimal("9007199254740992.5"), ListHandler.avg("n"));
        }
        assertNull(ListHandler.max("n"));
        assertNull(ListHandler.avg("n"));
        assertEquals("1", ExpressionUtils.executeScript("1", Collections.emptyList()));
    }
}
