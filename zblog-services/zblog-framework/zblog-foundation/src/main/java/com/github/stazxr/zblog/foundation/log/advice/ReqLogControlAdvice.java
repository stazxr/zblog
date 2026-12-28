package com.github.stazxr.zblog.foundation.log.advice;

import com.github.stazxr.zblog.foundation.log.cache.LogPathCacheManager;
import com.github.stazxr.zblog.foundation.log.context.LogTraceContext;
import com.github.stazxr.zblog.foundation.order.FilterOrder;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.util.net.IpUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.lang.Nullable;
import com.github.stazxr.zblog.foundation.rest.Result;
import com.github.stazxr.zblog.foundation.log.util.LogUtil;
import java.util.concurrent.TimeUnit;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 请求日志打印.
 *
 * @author SunTao
 * @since 2026-02-03
 */
@Component
public class ReqLogControlAdvice implements HandlerInterceptor, Ordered {
    private static final Logger log = LoggerFactory.getLogger("___flowLog___");

    private static final String FLOW = ReqLogControlAdvice.class.getName() + ".flow";
    static final String RESULT_CODE = FLOW + ".code";

    private final LogPathCacheManager logManager;

    /** 注入流水路径匹配策略。 */
    public ReqLogControlAdvice(LogPathCacheManager logManager) {
        this.logManager = logManager;
    }

    /** 同一请求的异步派发复用首次匹配结果，不重复打印请求。 */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod) || request.getAttribute(FLOW) != null) {
            return true;
        }
        try {
            HandlerMethod method = (HandlerMethod) handler;
            Router router = method.getMethodAnnotation(Router.class);
            if (router != null && logManager.enabledLog(request.getServletPath())) {
                ApiVersion version = method.getMethodAnnotation(ApiVersion.class);
                String fields = String.join("|", LogUtil.field(LogTraceContext.getTraceId()),
                        LogUtil.field(router.code()), LogUtil.field(version == null ? "" : version.value()),
                        "", LogUtil.field(IpUtils.getTrustedIp(request)));
                request.setAttribute(FLOW, new Flow(fields));
                log.info("REQ|{}|", fields);
            }
        } catch (RuntimeException ex) {
            log.error("请求日志打印失败", ex);
        }
        return true;
    }

    /** @return 当前请求是否已开始记录流水 */
    static boolean isLogging(HttpServletRequest request) {
        return request.getAttribute(FLOW) instanceof Flow;
    }

    /** 在 MVC 完成后统一记录业务码、HTTP 状态和耗时，覆盖异常处理与下载响应。 */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
                                @Nullable Exception ex) {
        Flow flow = (Flow) request.getAttribute(FLOW);
        if (flow == null || !flow.finished.compareAndSet(false, true)) {
            return;
        }
        String code = (String) request.getAttribute(RESULT_CODE);
        int status = response.getStatus();
        boolean failure = ex != null || status >= 400 || (code != null && !Result.SUCCESS_CODE.equals(code));
        if (code == null || (failure && Result.SUCCESS_CODE.equals(code))) {
            code = ex != null ? "EXCEPTION" : status >= 400 ? "HTTP_" + status : Result.SUCCESS_CODE;
        }
        long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - flow.start);
        String format = "RES|{}|{}|{}|{}|{}|";
        if (failure) {
            log.error(format, flow.fields, "01", LogUtil.field(code), elapsed, status);
        } else {
            log.info(format, flow.fields, "00", LogUtil.field(code), elapsed, status);
        }
    }

    /** 单次请求的固定流水字段，不保留请求体或响应内容。 */
    private static final class Flow {
        private final String fields;
        private final long start = System.nanoTime();
        private final java.util.concurrent.atomic.AtomicBoolean finished = new java.util.concurrent.atomic.AtomicBoolean();

        private Flow(String fields) {
            this.fields = fields;
        }
    }

    @Override
    public int getOrder() {
        return FilterOrder.REQ_LOG;
    }
}
