package com.github.stazxr.zblog.mail.util;

import com.github.stazxr.zblog.mail.domain.enums.MailTemplate;
import com.github.stazxr.zblog.foundation.notify.mail.MailException;
import com.github.stazxr.zblog.foundation.notify.mail.MailReceiver;
import com.github.stazxr.zblog.foundation.notify.mail.MailService;
import com.github.stazxr.zblog.foundation.notify.mail.autoconfigure.properties.MailTemplateProperties;
import org.junit.jupiter.api.Test;
import org.thymeleaf.spring5.SpringTemplateEngine;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class MailTemplateSenderTest {
    private final MailService service = mock(MailService.class);
    private final MailReceiver receiver = MailReceiver.setReceive("reader@example.org");
    private final MailTemplateSender sender;

    MailTemplateSenderTest() {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".ftl");
        resolver.setCharacterEncoding("UTF-8");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        sender = new MailTemplateSender(engine, service, new MailTemplateProperties());
    }

    @Test
    void templateCannotBeOverriddenByBusinessVariables() {
        Map<String, Object> variables = new HashMap<>();
        variables.put("content", "invalid");
        variables.put("code", "123456");
        variables.put("time", 5);
        variables.put("scene", "登录");
        sender.send(receiver, MailTemplate.EMAIL_CODE, variables);
        verify(service).sendHtmlMail(eq(receiver), eq(MailTemplate.EMAIL_CODE.getSubject()), contains("123456"));
    }

    @Test
    void rejectsIncompleteNoticeBeforeSending() {
        assertThrows(MailException.class, () -> sender.send(receiver, MailTemplate.ADD_USER_NOTICE, null));
        verifyNoInteractions(service);
    }
}
