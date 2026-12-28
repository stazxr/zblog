package com.github.stazxr.zblog.foundation.security.filter;

import com.github.stazxr.zblog.foundation.captcha.CaptchaVerifyResult;
import com.github.stazxr.zblog.foundation.captcha.handler.CaptchaHandler;
import com.github.stazxr.zblog.foundation.security.authn.userpass.numcode.LoginNumCodeErrorCode;
import com.github.stazxr.zblog.foundation.security.authn.userpass.numcode.LoginNumCodeException;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import javax.servlet.FilterChain;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** 验证登录过滤器的错误码映射与放行条件。 */
class ValidateLoginCodeFilterTest {
    private final CaptchaHandler handler = mock(CaptchaHandler.class);
    private final FilterChain chain = mock(FilterChain.class);
    private final ValidateLoginCodeFilter filter = new ValidateLoginCodeFilter();
    private final MockHttpServletRequest request = new MockHttpServletRequest("POST", "/login");
    private final MockHttpServletResponse response = new MockHttpServletResponse();
    private final AtomicReference<LoginNumCodeErrorCode> failure = new AtomicReference<>();

    ValidateLoginCodeFilterTest() {
        filter.setLoginPath("/login");
        filter.setCaptchaHandler(handler);
        filter.setAuthenticationFailureHandler((req, res, ex) ->
                failure.set(((LoginNumCodeException) ex).getErrorCode()));
        request.setAttribute(ValidateLoginCodeFilter.DEFAULT_CACHE_KEY, "id");
        request.setAttribute(ValidateLoginCodeFilter.DEFAULT_CODE_KEY, "1234");
    }

    @Test
    void onlySuccessContinuesLogin() throws Exception {
        when(handler.verifyCaptcha("id", "1234")).thenReturn(CaptchaVerifyResult.SUCCESS);
        filter.doFilter(request, response, chain);
        verify(chain).doFilter(request, response);
        assertNull(failure.get());
    }

    @Test
    void missingInputDoesNotConsumeCaptcha() throws Exception {
        request.removeAttribute(ValidateLoginCodeFilter.DEFAULT_CODE_KEY);
        assertRejected(LoginNumCodeErrorCode.ELOGNC001);
        verifyNoInteractions(handler);
    }

    @Test
    void missingIdentifierRejectsRequest() throws Exception {
        request.removeAttribute(ValidateLoginCodeFilter.DEFAULT_CACHE_KEY);
        assertRejected(LoginNumCodeErrorCode.ELOGNC000);
        verifyNoInteractions(handler);
    }

    @Test
    void expiredOrConsumedCaptchaIsRejected() throws Exception {
        when(handler.verifyCaptcha("id", "1234")).thenReturn(CaptchaVerifyResult.EXPIRED);
        assertRejected(LoginNumCodeErrorCode.ELOGNC002);
    }

    @Test
    void incorrectCaptchaIsRejected() throws Exception {
        when(handler.verifyCaptcha("id", "1234")).thenReturn(CaptchaVerifyResult.INCORRECT);
        assertRejected(LoginNumCodeErrorCode.ELOGNC003);
    }

    private void assertRejected(LoginNumCodeErrorCode expected) throws Exception {
        filter.doFilter(request, response, chain);
        assertEquals(expected, failure.get());
        verifyNoInteractions(chain);
    }
}
