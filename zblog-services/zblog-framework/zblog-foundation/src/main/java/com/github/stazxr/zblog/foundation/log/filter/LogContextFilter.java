package com.github.stazxr.zblog.foundation.log.filter;

import com.github.stazxr.zblog.foundation.context.Context;
import com.github.stazxr.zblog.foundation.log.context.LogTraceContext;
import com.github.stazxr.zblog.foundation.log.mdc.LogMdcUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

/**
 * 日志上下文过滤器
 *
 * @author SunTao
 * @since 2026-02-04
 */
public class LogContextFilter extends OncePerRequestFilter {
    private static final Logger log = LoggerFactory.getLogger(LogContextFilter.class);

    private static final String TRACE = LogContextFilter.class.getName() + ".trace";
    private static final String START = LogContextFilter.class.getName() + ".start";

    /** 异步重新派发时重新绑定同一请求的流水号。 */
    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }

    /** 进入时保留外层 MDC，退出时移除请求和 SQL 统计字段并还原外层上下文。 */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String previousTrace = LogTraceContext.getTraceId();
        long previousStart = LogTraceContext.getStartTime();
        Map<String, String> previous = MDC.getCopyOfContextMap();
        try {
            String traceId = (String) request.getAttribute(TRACE);
            if (traceId == null) {
                try {
                    traceId = Context.getTraceId();
                } catch (RuntimeException ex) {
                    log.warn("请求上下文不可用，使用本次请求的临时流水号", ex);
                }
                if (traceId == null || !traceId.matches("[a-zA-Z0-9._:-]{1,100}")) {
                    traceId = UUID.randomUUID().toString().replace("-", "");
                }
                request.setAttribute(TRACE, traceId);
                request.setAttribute(START, System.currentTimeMillis());
            }
            long start = (Long) request.getAttribute(START);
            LogTraceContext.setTraceId(traceId);
            LogTraceContext.setStartTime(start);
            MDC.put("traceId", traceId);
            MDC.put("receivedAt", String.valueOf(start));
            if (!response.isCommitted()) {
                response.setHeader("X-Trace-Id", traceId);
            }
            try {
                LogMdcUtil.initMdc();
            } catch (RuntimeException ex) {
                log.warn("初始化系统日志字段失败", ex);
            }
            filterChain.doFilter(request, response);
        } finally {
            LogTraceContext.clear();
            if (previousTrace != null) {
                LogTraceContext.setTraceId(previousTrace);
            }
            if (previousStart > 0) {
                LogTraceContext.setStartTime(previousStart);
            }
            if (previous == null || previous.isEmpty()) {
                MDC.clear();
            } else {
                MDC.setContextMap(previous);
            }
        }
    }
}
