package com.github.stazxr.zblog.user.spi;

/** 新用户通知邮件发送接口 */
public interface UserWelcomeMailer {
    /**
     * 发送账号开通通知
     *
     * @param email 收件邮箱
     * @param username 登录账号
     * @param password 初始密码
     */
    void send(String email, String username, String password);
}
