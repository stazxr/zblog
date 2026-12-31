package com.github.stazxr.zblog.base.adapter;

import com.github.stazxr.zblog.mail.api.MailApi;
import com.github.stazxr.zblog.user.spi.UserWelcomeMailer;
import org.springframework.stereotype.Component;


/** 使用系统邮件模板发送账号开通通知 */
@Component
public class UserWelcomeMailAdapter implements UserWelcomeMailer {
    private final MailApi mailApi;

    public UserWelcomeMailAdapter(MailApi mailApi) {
        this.mailApi = mailApi;
    }

    @Override
    public void send(String email, String username, String password) {
        mailApi.sendWelcome(email, username, password);
    }
}
