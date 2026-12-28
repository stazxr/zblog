package com.github.stazxr.zblog.foundation.rest.advice;

import com.github.stazxr.zblog.foundation.exception.BaseException;
import com.github.stazxr.zblog.foundation.exception.ServiceException;
import com.github.stazxr.zblog.foundation.exception.SystemException;
import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import com.github.stazxr.zblog.foundation.exception.support.MessageSupportLoader;
import com.github.stazxr.zblog.foundation.order.FilterOrder;
import com.github.stazxr.zblog.foundation.rest.Result;
import com.github.stazxr.zblog.foundation.rest.ResultType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理器
 *
 * <p>统一捕获系统中抛出的异常，并返回统一 {@link Result} 格式。</p>
 */
@RestControllerAdvice
public class ExceptionAdvice implements Ordered {
    private static final Logger log = LoggerFactory.getLogger(ExceptionAdvice.class);

    /**
     * 获取登录用户信息失败异常
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(InsufficientAuthenticationException.class)
    public Result<Void> handleMissingLogin(InsufficientAuthenticationException e) {
        return Result.<Void>failure("401", "登录状态已失效，请重新登录").type(ResultType.JWT_FAILED_WITHOUT_REFRESH);
    }

    /**
     * 业务异常
     */
    @ExceptionHandler(ServiceException.class)
    public Result<Void> handleService(ServiceException e) {
        return Result.failure(e.hasErrorCode() ? e.getCode() : ErrorCode.DEFAULT_SYSTEM_ERROR_CODE, e.getMessage());
    }

    /**
     * 技术异常
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(SystemException.class)
    public Result<Void> handleSystem(SystemException e) {
        log.error("SystemException occurred", e);
        if (e.hasErrorCode()) {
            return Result.failure(e.getCode(), e.getMessage());
        }
        return Result.failure(ErrorCode.DEFAULT_SYSTEM_ERROR_CODE, MessageSupportLoader.getMessage("error.system.unknown"));
    }

    /**
     * BaseException 及其他子类兜底
     */
    @ExceptionHandler(BaseException.class)
    public Result<Void> handleBase(BaseException e) {
        // 这里处理未明确分类的 BaseException
        if (e instanceof ServiceException) {
            return handleService((ServiceException) e);
        } else if (e instanceof SystemException) {
            return handleSystem((SystemException) e);
        } else {
            log.error("Unknown BaseException occurred", e);
            String errorCode = ErrorCode.DEFAULT_SYSTEM_ERROR_CODE;
            String errorMessage = e.getMessage();
            if (e.hasErrorCode()) {
                errorCode = e.getCode();
            }
            return Result.failure(errorCode, errorMessage);
        }
    }

    /**
     * 异常兜底
     */
    @ExceptionHandler(Throwable.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleThrowable(Throwable e) {
        log.error("Unhandled exception occurred", e);
        String errorCode = ErrorCode.DEFAULT_SYSTEM_ERROR_CODE;
        String errorMessage = MessageSupportLoader.getMessage("error.system.unknown");
        return Result.failure(errorCode, errorMessage);
    }

    @Override
    public int getOrder() {
        return FilterOrder.GLOBAL_EXP_ADVICE;
    }
}
