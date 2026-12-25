package com.github.stazxr.zblog.foundation.log.advice;

import com.github.stazxr.zblog.foundation.order.FilterOrder;
import com.github.stazxr.zblog.foundation.rest.Result;
import org.springframework.core.MethodParameter;
import org.springframework.core.Ordered;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.lang.Nullable;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import javax.servlet.http.HttpServletRequest;

/**
 * 响应日志打印.
 *
 * @author SunTao
 * @since 2024-05-16
 */
@RestControllerAdvice
public class ResLogControlAdvice implements ResponseBodyAdvice<Object>, Ordered {
    private final HttpServletRequest request;

    /** 通过请求属性向完成回调传递业务码。 */
    public ResLogControlAdvice(HttpServletRequest request) {
        this.request = request;
    }

    /** 全局异常处理方法本身没有 Router 注解，同样需要读取其业务结果。 */
    @Override
    public boolean supports(MethodParameter parameter, Class converterType) {
        return ReqLogControlAdvice.isLogging(request);
    }

    /** 只提取结果码，不改写响应、不序列化响应体。 */
    @Override
    @Nullable
    public Object beforeBodyWrite(@Nullable Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class selectedConverterType, ServerHttpRequest req, ServerHttpResponse res) {
        if (body instanceof Result) {
            String code = ((Result<?>) body).getCode();
            request.setAttribute(ReqLogControlAdvice.RESULT_CODE, code == null ? "UNKNOWN" : code);
        }
        return body;
    }

    @Override
    public int getOrder() {
        return FilterOrder.RES_LOG;
    }
}
