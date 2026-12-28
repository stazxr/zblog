package com.github.stazxr.zblog.foundation.validation;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import com.github.stazxr.zblog.foundation.order.FilterOrder;
import com.github.stazxr.zblog.foundation.rest.Result;
import com.github.stazxr.zblog.foundation.rest.ResultType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolationException;
import javax.validation.UnexpectedTypeException;

/**
 * 全局参数校验异常处理器
 *
 * @author SunTao
 * @since 2025-08-01
 */
@RestControllerAdvice
public class ValidatorExceptionHandler implements Ordered {
    private static final Logger log = LoggerFactory.getLogger(ValidatorExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        ErrorCode errorCode = ValidationErrorCode.EVALIA000;
        String message = ex.getBindingResult().getAllErrors().stream().findFirst()
                .map(ObjectError::getDefaultMessage).orElseGet(errorCode::getMessage);
        log.debug("参数校验失败: {}", message);
        return failure(errorCode.getCode(), message);
    }

    @ExceptionHandler(AssertException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleAssertException(AssertException ex) {
        log.debug("数据校验失败: {}", ex.getMessage());
        return failure(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler(value = {
        BindException.class,
        TypeMismatchException.class,
        UnexpectedTypeException.class,
        ConstraintViolationException.class,
        ServletRequestBindingException.class,
        HttpMessageNotReadableException.class,
        MissingServletRequestParameterException.class
    })
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> badRequestExceptionHandler(Exception ex) {
        log.debug("请求参数格式错误: {}", ex.getClass().getSimpleName());
        ErrorCode errorCode = ValidationErrorCode.EVALIA002;
        return failure(errorCode.getCode(), errorCode.getMessage());
    }

    /** 保留 405 及服务端支持的请求方式。 */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Result<Void>> methodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        HttpHeaders headers = new HttpHeaders();
        if (ex.getSupportedHttpMethods() != null) {
            headers.setAllow(ex.getSupportedHttpMethods());
        }
        return new ResponseEntity<>(badRequestExceptionHandler(ex), headers, HttpStatus.METHOD_NOT_ALLOWED);
    }

    /** 请求体类型不受支持。 */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public Result<Void> unsupportedMedia(HttpMediaTypeNotSupportedException ex) {
        return badRequestExceptionHandler(ex);
    }

    /** 兼容开启未匹配路由抛出异常的 MVC 配置。 */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> notFound(NoHandlerFoundException ex) {
        return Result.failure("404", HttpStatus.NOT_FOUND.getReasonPhrase());
    }

    private Result<Void> failure(String errorCode, String errorMessage) {
        return Result.<Void>failure(errorCode, errorMessage).type(ResultType.PARAM_FAILED);
    }

    @Override
    public int getOrder() {
        return FilterOrder.VALIDATION_EXP_ADVICE;
    }
}
