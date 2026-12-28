package com.github.stazxr.zblog.foundation.notify.mail;

import org.junit.jupiter.api.Test;
import com.github.stazxr.zblog.foundation.notify.mail.impl.MailServiceImpl;
import org.springframework.mail.javamail.JavaMailSender;
import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import java.util.Properties;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MailDeliveryTest {
    private final JavaMailSender sender = mock(JavaMailSender.class);
    private final MailService service = new MailServiceImpl(sender);
    private final MailReceiver receiver = MailReceiver.setReceive("reader@example.org");

    @Test
    void rejectsInvalidHeadersAndAddresses() {
        assertThrows(MailException.class, () -> service.sendSimpleMail(receiver, "主题\r\nCc: other@example.org", "正文"));
        when(sender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        assertThrows(MailException.class, () -> service.sendHtmlMail(MailReceiver.setReceive("invalid"), "通知", "正文"));
        verify(sender, never()).send(any(MimeMessage.class));
    }

    @Test
    void preservesTransportFailureWithoutRetry() {
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(sender.createMimeMessage()).thenReturn(message);
        RuntimeException failure = new IllegalStateException("SMTP unavailable");
        doThrow(failure).when(sender).send(message);
        MailException ex = assertThrows(MailException.class, () -> service.sendHtmlMail(receiver, "通知", "正文"));
        assertSame(failure, ex.getCause());
        verify(sender).send(message);
    }
}
