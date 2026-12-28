package com.github.stazxr.zblog.foundation.ratelimit;

import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.ratelimit.aspect.RateLimitAspect;
import com.github.stazxr.zblog.foundation.ratelimit.core.RateLimitService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 限流范围及异常策略回归测试。 */
class RateLimitTest {
    @AfterEach
    void resetRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    @RateLimit(time = 60, count = 1, enableIp = true, enableApi = false)
    public void byIp() {
    }

    @RateLimit(time = 60, count = 1, failClosed = true)
    public void byApi() {
    }

    @Test
    void failurePolicyAndDimensionsAreIndependent() throws Throwable {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/visitor");
        request.setRemoteAddr("192.0.2.1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
        RateLimitService service = mock(RateLimitService.class);
        when(service.tryAcquire(anyList(), eq(60), eq(1))).thenThrow(new IllegalStateException("offline"));
        RateLimitAspect aspect = new RateLimitAspect(service);
        ProceedingJoinPoint point = mock(ProceedingJoinPoint.class);
        aspect.around(point, getClass().getMethod("byIp").getAnnotation(RateLimit.class));
        verify(service).tryAcquire(Collections.singletonList("limit:ip:192.0.2.1:/visitor"), 60, 1);
        assertThrows(RateLimitException.class,
                () -> aspect.around(point, getClass().getMethod("byApi").getAnnotation(RateLimit.class)));
        verify(service).tryAcquire(Collections.singletonList("limit:api:/visitor"), 60, 1);
        verify(point, times(1)).proceed();
    }
}
