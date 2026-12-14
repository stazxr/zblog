package com.github.stazxr.zblog.foundation.security.authn.handler;

import com.github.stazxr.zblog.foundation.i18n.I18nUtils;
import com.github.stazxr.zblog.foundation.rest.Result;
import com.github.stazxr.zblog.foundation.rest.util.ResponseUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 自定义登出成功处理器，实现 Spring Security 提供的 {@link LogoutSuccessHandler} 接口。
 * 负责处理用户登出成功后的操作，如记录日志和返回 JSON 响应。
 *
 * @author SunTao
 * @since 2024-11-18
 */
@Component
public class LogoutSuccessHandlerImpl implements LogoutSuccessHandler {
    /**
     * 处理用户登出成功事件。
     *
     * @param request       当前 HTTP 请求
     * @param response      当前 HTTP 响应
     * @param authentication 当前用户的认证信息，可能为空
     * @throws IOException 可能的 IO 异常
     */
    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException {
        String message = I18nUtils.getMessage("res.logout.success");
        ResponseUtils.responseJsonWriter(response, Result.success(message));
    }
}
