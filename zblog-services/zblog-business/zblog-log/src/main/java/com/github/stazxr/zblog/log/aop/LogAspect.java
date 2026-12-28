package com.github.stazxr.zblog.log.aop;

import com.github.stazxr.zblog.log.util.LogContentFormatter;
import com.github.stazxr.zblog.foundation.exception.BaseException;
import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import com.github.stazxr.zblog.log.annotation.IgnoreLog;
import com.github.stazxr.zblog.log.autoconfigure.properties.LogProperties;
import com.github.stazxr.zblog.log.domain.entity.Log;
import com.github.stazxr.zblog.log.domain.enums.LogType;
import com.github.stazxr.zblog.foundation.rest.Result;
import com.github.stazxr.zblog.log.service.AsyncLogService;
import com.github.stazxr.zblog.log.service.impl.LogTelemetry;
import com.github.stazxr.zblog.util.StringUtils;
import com.github.stazxr.zblog.util.ThrowableUtils;
import com.github.stazxr.zblog.util.net.IpUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 切面日志
 *
 * @author SunTao
 * @since 2021-05-16
 */
@Aspect
public class LogAspect {
    private static final Logger log = LoggerFactory.getLogger(LogAspect.class);

    private final LogTelemetry logTelemetry;

    private final AsyncLogService asyncLogService;

    private final LogProperties logProperties;

    private static final String[] IGNORED_PARAMS = {"HttpServletResponse", "HttpServletRequest", "MultipartFile", "MultipartFile[]"};

    public LogAspect(AsyncLogService asyncLogService, LogProperties logProperties, LogTelemetry logTelemetry) {
        this.logTelemetry = logTelemetry;
        this.asyncLogService = asyncLogService;
        this.logProperties = logProperties;
        log.info("日志组件已启用...");
    }

    /**
     * 配置接口的切入点
     */
    @Pointcut("execution(public * com.github.stazxr.zblog..*Controller.*(..))")
    public void controllerPointCut() {
    }

    /**
     * 记录日志
     *
     * @param joinPoint join point for advice
     */
    @Around("controllerPointCut()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        LocalDateTime eventTime = LocalDateTime.now();
        long startTime = System.currentTimeMillis();
        boolean success = false;
        Object result = null;
        Exception exception = null;

        try {
            Object o = joinPoint.proceed();
            success = !(o instanceof Result) || Result.SUCCESS_CODE.equals(((Result<?>) o).getCode());
            result = o;
            return o;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            if (logProperties.isEnabled()) {
                // 只有在开关开启的情况下才记录切面日志
                long costTime = System.currentTimeMillis() - startTime;
                saveLog(joinPoint, result, eventTime, costTime, success, exception);
            }
        }
    }

    /**
     * 保存切面日志
     */
    private void saveLog(ProceedingJoinPoint joinPoint, Object result, LocalDateTime eventTime, long costTime, boolean success, Exception exception) {
        try {
            // 获取方法签名
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();

            // 是否忽略切面日志
            if (method.isAnnotationPresent(IgnoreLog.class)) {
                return;
            }

            // 获取路由信息，如果接口未标注 @Router 注解，则不记录日志
            Router router = method.getAnnotation(Router.class);
            if (router == null) {
                return;
            }

            // 获取请求信息和用户信息
            HttpServletRequest request = getHttpServletRequest();
            String username = getLoginUser();

            // 获取日志描述信息
            LogType logType = LogType.INTERFACES;
            String description = router.name();
            com.github.stazxr.zblog.log.annotation.Log operationLog = method.getAnnotation(com.github.stazxr.zblog.log.annotation.Log.class);
            if (operationLog != null) {
                logType = LogType.OPERATION;
                if (StringUtils.isNotBlank(operationLog.value())) {
                    description = operationLog.value();
                }
            }

            // 初始化日志
            boolean operation = operationLog != null;
            if (logProperties.option(operation ? "operations" : "interfaces", 1) == 0) {
                return;
            }
            logTelemetry.count(eventTime, router.code(), description, operation, success, costTime);
            if (!operation && success && costTime < logProperties.option("slow", 1000)
                    && java.util.concurrent.ThreadLocalRandom.current().nextInt(100) >= logProperties.option("sample", 100)) {
                return;
            }
            logTelemetry.stage();
            Log log = initLog(request, success, exception);
            if (!success && result instanceof Result) {
                Result<?> response = (Result<?>) result;
                log.setErrorCode(response.getCode());
                log.setExecMessage(LogContentFormatter.text(response.getMessage(), 2048));
            }
            // 与统一异常处理保持一致，业务错误码优先，普通异常和空错误码使用系统兜底码。
            if (!success && StringUtils.isBlank(log.getErrorCode())) {
                log.setErrorCode(exception instanceof InsufficientAuthenticationException ? "401" : ErrorCode.DEFAULT_SYSTEM_ERROR_CODE);
            }
            log.setLogType(logType.getValue());
            log.setDescription(description);
            log.setInterfaceCode(router.code());
            log.setOperateUser(username);
            log.setEventTime(eventTime);
            log.setCreateDate(eventTime.toLocalDate());
            log.setCostTime(costTime);

            // 参数信息
            boolean recordContent = operationLog == null || operationLog.recordContent();
            if (recordContent && logProperties.option("params", logProperties.isRecordParam() ? 1 : 0) == 1) {
                log.setRequestParam(getParameter(method, joinPoint.getArgs()));
            }
            if (recordContent && logProperties.option("results", logProperties.isRecordResult() ? 1 : 0) == 1
                    && !request.getRequestURI().contains("/api/logs/")) {
                log.setRequestResult(LogContentFormatter.snapshot(result, logProperties.option("resultLimit", logProperties.getMaxResultLength())));
            }
            if (logProperties.isAsync()) {
                asyncLogService.saveAsync(log);
            } else {
                asyncLogService.saveNow(log);
            }
        } catch (Exception e) {
            log.error("切面日志记录失败", e);
        }
    }

    private Log initLog(HttpServletRequest request, boolean success, Exception exception) {
        Log log = new Log();
        log.setId(SequenceUtils.getId());
        log.setTraceId(MDC.get("traceId"));
        log.setExecResult(success);


        // 获取请求信息
        String ua = IpUtils.getUserAgent(request);
        String requestIp = IpUtils.getTrustedIp(request);

        log.setRequestIp(requestIp);
        log.setRequestUri(request.getRequestURI());
        log.setRequestMethod(request.getMethod().toUpperCase(Locale.ROOT));

        log.setUserAgent(ua == null ? "" : ua.substring(0, Math.min(512, ua.length())));

        // 设置返回信息和异常信息
        if (exception != null) {
            if (exception instanceof BaseException) {
                BaseException be = (BaseException) exception;
                log.setExecMessage(be.getMessage());
                log.setErrorCode(be.getCode());
            } else {
                log.setExecMessage("系统异常：" + exception.getMessage());
            }
            log.setExecMessage(LogContentFormatter.text(log.getExecMessage(), 2048));
            if (logProperties.option("stack", 1) == 1) {
                log.setExceptionDetail(LogContentFormatter.text(ThrowableUtils.getStackTrace(exception), logProperties.option("stackLimit", 16000)));
            }
        } else {
            log.setExecMessage(success ? "操作成功" : "操作失败");
        }

        return log;
    }

    private String getParameter(Method method, Object[] args) {
        List<Object> argList = new ArrayList<>();
        Parameter[] parameters = method.getParameters();

        for (int i = 0; i < parameters.length; i++) {
            Parameter parameter = parameters[i];
            if (Arrays.asList(IGNORED_PARAMS).contains(parameter.getType().getSimpleName())) {
                continue;
            }

            Object arg = args[i];
            if (arg == null) {
                continue;
            }

            RequestBody requestBody = parameter.getAnnotation(RequestBody.class);
            RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
            if (requestBody != null) {
                argList.add(arg);
            } else {
                Map<String, Object> map = new HashMap<>(4);
                String key = requestParam != null ? requestParam.value() : parameter.getName();
                if (StringUtils.isEmpty(key)) {
                    key = parameter.getName();
                }
                map.put(key, arg);
                argList.add(map);
            }
        }

        if (argList.isEmpty()) {
            return "";
        }

        return LogContentFormatter.snapshot(argList.size() == 1 ? argList.get(0) : argList,
                logProperties.option("paramLimit", logProperties.getMaxParamLength()));
    }

    private String getLoginUser() {
        try {
            return SecurityUtils.getUserName();
        } catch (Exception e) {
            return "anonymous";
        }
    }

    private HttpServletRequest getHttpServletRequest() {
        return ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes())).getRequest();
    }
}
