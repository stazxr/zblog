package com.github.stazxr.zblog.foundation.rest.advice;

import com.github.stazxr.zblog.foundation.exception.code.ErrorCode;
import com.github.stazxr.zblog.foundation.exception.support.MessageSupportLoader;
import com.github.stazxr.zblog.foundation.order.FilterOrder;
import com.github.stazxr.zblog.foundation.rest.IgnoreResult;
import com.github.stazxr.zblog.foundation.rest.Result;
import com.github.stazxr.zblog.foundation.rest.autoconfigure.properties.RestProperties;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONWriter;
import org.springframework.core.io.Resource;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.http.converter.ResourceHttpMessageConverter;
import org.springframework.http.converter.ResourceRegionHttpMessageConverter;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.http.server.ServletServerHttpResponse;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import org.springframework.core.MethodParameter;
import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.Collections;
import java.util.Map;
import java.io.InputStream;
import java.util.List;

/**
 * 全局统一返回体
 *
 * @author SunTao
 * @since 2026-01-25
 */
@RestControllerAdvice
public class ResultAdvice implements ResponseBodyAdvice<Object>, Ordered {

    private final String errorPath;

    /**
     * 不需要进行统一包装的接口列表
     */
    private final List<String> notPackageUriList;

    public ResultAdvice(RestProperties properties) {
        this.errorPath = properties.getErrorPath();
        List<String> notPackageUris = properties.getNotPackageUris();
        this.notPackageUriList = notPackageUris == null ? Collections.emptyList() : notPackageUris;
    }

    @Override
    public boolean supports(MethodParameter returnType, @Nullable Class<? extends HttpMessageConverter<?>> clazz) {
        // 如果方法上有 @IgnoreResult 注解，不包装
        return !returnType.hasMethodAnnotation(IgnoreResult.class)
                && (clazz == null || (!ByteArrayHttpMessageConverter.class.isAssignableFrom(clazz)
                && !ResourceHttpMessageConverter.class.isAssignableFrom(clazz)
                && !ResourceRegionHttpMessageConverter.class.isAssignableFrom(clazz)));
    }

    @Override
    public Object beforeBodyWrite(Object data, @Nullable MethodParameter parameter,
            @Nullable MediaType mediaType, @Nullable Class<? extends HttpMessageConverter<?>> clazz,
            ServerHttpRequest request, @Nullable ServerHttpResponse response) {
        String uri = request.getURI().getPath();
        if (notPackageUriList.contains(uri) || data instanceof Resource || data instanceof byte[]
                || data instanceof InputStream || data instanceof StreamingResponseBody
                || (mediaType != null && MediaType.TEXT_EVENT_STREAM.equalsTypeAndSubtype(mediaType))) {
            return data;
        }
        if (response instanceof ServletServerHttpResponse) {
            int status = ((ServletServerHttpResponse) response).getServletResponse().getStatus();
            if (status == 204 || status == 205 || status == 304) {
                return null;
            }
        }
        if (data instanceof Result) {
            return data;
        }

        Result<?> result;
        if (uri.equals(errorPath)) {
            Object status = data instanceof Map ? ((Map<?, ?>) data).get("status") : null;
            if ("404".equals(String.valueOf(status))) {
                // 保留原有 404 响应协议。
                return data;
            }
            result = Result.failure(ErrorCode.DEFAULT_SYSTEM_ERROR_CODE,
                    MessageSupportLoader.getMessage("error.system.unknown"));
        } else {
            result = data == null ? Result.success() : Result.success().data(data);
        }

        // Spring 已按方法声明选择字符串转换器，不能直接交给它 Result 对象。
        if (clazz != null && StringHttpMessageConverter.class.isAssignableFrom(clazz)) {
            if (response != null) {
                response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            }
            return JSON.toJSONString(result, JSONWriter.Feature.WriteMapNullValue, JSONWriter.Feature.WriteLongAsString);
        }
        return result;
    }

    @Override
    public int getOrder() {
        return FilterOrder.REST_ADVICE;
    }
}
