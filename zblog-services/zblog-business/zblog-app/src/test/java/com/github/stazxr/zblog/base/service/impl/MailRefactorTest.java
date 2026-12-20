package com.github.stazxr.zblog.base.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.stazxr.zblog.base.domain.dto.MailConfigDto;
import com.github.stazxr.zblog.base.mapper.MailCenterMapper;
import com.github.stazxr.zblog.base.mapper.MailDeliveryMapper;
import com.github.stazxr.zblog.base.service.MailDeliveryService;
import com.github.stazxr.zblog.foundation.encryption.secret.SecretService;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import javax.mail.Message;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MailRefactorTest {
    private final MailDeliveryMapper mailDeliveryMapper = mock(MailDeliveryMapper.class);

    private final SecretService secretService = new SecretService(new byte[32]);

    private final MailConfigDto mailConfigDto = new MailConfigDto();

    private final JavaMailSenderImpl mailSender = mock(JavaMailSenderImpl.class);

    private MimeMessage createMessage(String subject) throws Exception {
        mailConfigDto.setAddress("sender@example.org");
        MimeMessage message = new JavaMailSenderImpl().createMimeMessage();
        message.setSubject(subject, "UTF-8");
        message.setText("test");
        message.setRecipient(Message.RecipientType.TO, new InternetAddress("receiver@example.org"));
        return message;
    }

    @Test
    void recordFailureDoesNotChangeDeliveryResult() throws Exception {
        MailDeliveryService mailDeliveryService = mock(MailDeliveryService.class);
        MailSendServiceImpl mailSendService = new MailSendServiceImpl(null, mailDeliveryService);
        MimeMessage message = createMessage("通知");
        doThrow(new IllegalStateException()).when(mailDeliveryService).saveMailDelivery(message, true, null);
        mailSendService.deliver(mailConfigDto, mailSender, message, null);
        verify(mailSender).send(message);
        assertEquals(mailConfigDto.getAddress(), ((InternetAddress) message.getFrom()[0]).getAddress());
    }

    @Test
    void failedVerificationCodeIsNeverRetried() throws Exception {
        MailDeliveryService service = new MailDeliveryServiceImpl(mailDeliveryMapper, secretService);
        MailSendServiceImpl mailSendService = new MailSendServiceImpl(null, service);
        MimeMessage message = createMessage("邮箱验证码");
        doThrow(new MailSendException("failed")).when(mailSender).send(message);
        assertThrows(MailSendException.class, () -> mailSendService.deliver(mailConfigDto, mailSender, message, null));
        verify(mailDeliveryMapper).insertMailDelivery(eq("r***@example.org"), eq("验证码"), eq("失败"),
                anyString(), isNull(), isNull());
    }

    @Test
    void unconfiguredAndInvalidSender() {
        MailCenterServiceImpl service = new MailCenterServiceImpl(mock(MailCenterMapper.class), secretService, new ObjectMapper());
        assertFalse(service.queryMailConfig().getForm().isEnabled());
        mailConfigDto.setHost("smtp.qq.com");
        mailConfigDto.setAddress("sender@example.org");
        mailConfigDto.setAuth(false);
        mailConfigDto.setName("一隅藏记");
        assertNull(service.validateAndResolvePassword(mailConfigDto));
        mailConfigDto.setName("name\r\nBcc: other@example.org");
        assertThrows(IllegalArgumentException.class, () -> service.validateAndResolvePassword(mailConfigDto));
    }

    @Test
    void verifyMapperBindings() throws Exception {
        Configuration configuration = new Configuration();
        for (Class<?> mapper : new Class<?>[]{MailCenterMapper.class, MailDeliveryMapper.class}) {
            String path = "/mapper/" + mapper.getSimpleName() + ".xml";
            try (InputStream inputStream = getClass().getResourceAsStream(path)) {
                new XMLMapperBuilder(inputStream, configuration, path, configuration.getSqlFragments()).parse();
            }
            for (java.lang.reflect.Method method : mapper.getDeclaredMethods()) {
                assertTrue(configuration.hasStatement(mapper.getName() + "." + method.getName()));
            }
        }
    }
}
