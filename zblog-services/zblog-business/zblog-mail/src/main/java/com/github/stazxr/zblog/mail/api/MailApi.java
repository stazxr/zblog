package com.github.stazxr.zblog.mail.api;

/** 业务邮件发送接口 */
public interface MailApi {
    /**
     * 发送邮箱验证码
     *
     * @param email 收件地址
     * @param code 验证码
     * @param minutes 有效分钟数
     * @param scene 使用场景
     */
    void sendCode(String email, String code, long minutes, String scene);

    /**
     * 发送新用户通知
     *
     * @param email 收件地址
     * @param username 用户名
     * @param password 初始密码
     */
    void sendWelcome(String email, String username, String password);
}
