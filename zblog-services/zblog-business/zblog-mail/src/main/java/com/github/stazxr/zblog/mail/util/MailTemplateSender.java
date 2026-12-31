package com.github.stazxr.zblog.mail.util;

import com.github.stazxr.zblog.foundation.notify.mail.MailException;
import com.github.stazxr.zblog.foundation.notify.mail.MailReceiver;
import com.github.stazxr.zblog.foundation.notify.mail.MailService;
import com.github.stazxr.zblog.foundation.notify.mail.autoconfigure.properties.MailTemplateProperties;
import com.github.stazxr.zblog.mail.domain.enums.MailTemplate;
import com.github.stazxr.zblog.core.base.BaseErrorCode;
import com.github.stazxr.zblog.util.time.DateUtils;
import org.springframework.stereotype.Component;
import com.github.stazxr.zblog.mail.api.MailApi;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 模板邮件发送工具类
 *
 * @author SunTao
 * @since 2026-01-16
 */
@Component
public class MailTemplateSender implements MailApi {
    private final TemplateEngine templateEngine;

    private final MailService mailService;

    private final MailTemplateProperties mailTemplateProperties;

    public MailTemplateSender(TemplateEngine templateEngine,
            MailService mailService,
            MailTemplateProperties mailTemplateProperties) {
        this.templateEngine = templateEngine;
        this.mailService = mailService;
        this.mailTemplateProperties = mailTemplateProperties;
    }

    /**
     * 通用模板邮件发送
     */
    public void send(MailReceiver receiver, MailTemplate template, Map<String, Object> variables) {
        try {
            template.validateVariables(variables);
            Context ctx = new Context();
            if (variables != null) {
                ctx.setVariables(variables);
            }
            // 模板路径和站点信息由系统指定，业务变量不能覆盖。
            ctx.setVariable("year", DateUtils.formatNow("yyyy"));
            MailTemplateProperties.Website website = mailTemplateProperties.getWebsite();
            if (website != null) {
                ctx.setVariable("websiteName", website.getName());
                ctx.setVariable("websiteUrl", website.getUrl());
            } else {
                ctx.setVariable("websiteName", "");
                ctx.setVariable("websiteUrl", "");
            }
            ctx.setVariable("content", template.getContentTemplate());

            // 发送邮件
            String html = templateEngine.process("mail/layout", ctx);
            if (html == null || html.trim().isEmpty()) {
                throw new IllegalStateException("邮件模板渲染结果为空");
            }
            mailService.sendHtmlMail(receiver, template.getSubject(), html);
        } catch (MailException e) {
            // 邮件服务器故障
            throw e;
        } catch (Exception e) {
            // 邮件发送失败
            throw new MailException(BaseErrorCode.SCOREA004, e);
        }
    }

    @Override
    public void sendCode(String email, String code, long minutes, String scene) {
        Map<String, Object> variables = new LinkedHashMap<>();
        variables.put("code", code);
        variables.put("time", minutes);
        variables.put("scene", scene);
        send(MailReceiver.setReceive(email), MailTemplate.EMAIL_CODE, variables);
    }

    @Override
    public void sendWelcome(String email, String username, String password) {
        Map<String, Object> variables = new LinkedHashMap<>();
        variables.put("username", username);
        variables.put("password", password);
        send(MailReceiver.setReceive(email), MailTemplate.ADD_USER_NOTICE, variables);
    }
}
