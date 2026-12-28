package com.github.stazxr.zblog.foundation.log.filter;

import org.junit.jupiter.api.Test;
import com.github.stazxr.zblog.foundation.log.context.LogTraceContext;
import com.github.stazxr.zblog.foundation.thread.decorator.ContextTaskDecorator;
import com.github.stazxr.zblog.foundation.thread.monitor.TaskMetrics;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import javax.servlet.DispatcherType;
import javax.servlet.ServletException;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class TraceLifecycleTest {
    @Test
    void reusesTraceOnRedispatchAndRestoresOuterContext() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        LogContextFilter filter = new LogContextFilter();
        LogTraceContext.setTraceId("outer");
        LogTraceContext.setStartTime(12);
        MDC.put("traceId", "outer");
        try {
            assertThrows(ServletException.class, () -> filter.doFilter(request, response, (req, res) -> {
                assertEquals(response.getHeader("X-Trace-Id"), MDC.get("traceId"));
                throw new ServletException("test");
            }));
            String trace = response.getHeader("X-Trace-Id");
            assertNotNull(trace);
            assertEquals("outer", LogTraceContext.getTraceId());
            assertEquals(12, LogTraceContext.getStartTime());
            request.setDispatcherType(DispatcherType.ASYNC);
            filter.doFilter(request, response, (req, res) -> assertEquals(trace, LogTraceContext.getTraceId()));
            assertEquals("outer", MDC.get("traceId"));
        } finally {
            LogTraceContext.clear();
            MDC.clear();
        }
    }

    @Test
    void workerOnlySeesDecoratedTaskTrace() throws Exception {
        ExecutorService worker = Executors.newSingleThreadExecutor();
        try {
            LogTraceContext.setTraceId("captured");
            ContextTaskDecorator decorator = new ContextTaskDecorator(new TaskMetrics(), () -> true);
            Runnable task = decorator.decorate(() -> assertEquals("captured", LogTraceContext.getTraceId()));
            assertNull(worker.submit(LogTraceContext::getTraceId).get(5, TimeUnit.SECONDS));
            worker.submit(task).get(5, TimeUnit.SECONDS);
            assertNull(worker.submit(LogTraceContext::getTraceId).get(5, TimeUnit.SECONDS));
        } finally {
            worker.shutdownNow();
            LogTraceContext.clear();
        }
    }
}
