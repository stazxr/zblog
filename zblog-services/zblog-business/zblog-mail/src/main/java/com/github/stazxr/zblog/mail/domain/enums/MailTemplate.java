package com.github.stazxr.zblog.mail.domain.enums;

/**
 * 邮箱发送模版
 *
 * @author SunTao
 * @since 2026-01-16
 */
public enum MailTemplate {
    EMAIL_CODE("mail/emailCode", "邮箱验证码", "code", "time", "scene"),

    ADD_USER_NOTICE("mail/addUserNotice", "用户创建通知", "username", "password");

    private final String contentTemplate;

    private final String subject;

    private final String[] requiredVariables;

    MailTemplate(String contentTemplate, String subject, String... requiredVariables) {
        this.requiredVariables = requiredVariables;
        this.contentTemplate = contentTemplate;
        this.subject = subject;
    }

    /** 模板必填变量缺失时终止投递，错误信息不包含变量值。 */
    public void validateVariables(java.util.Map<String, Object> variables) {
        for (String key : requiredVariables) {
            Object value = variables == null ? null : variables.get(key);
            if (value == null || value.toString().trim().isEmpty()) {
                throw new IllegalArgumentException("邮件模板缺少参数 " + key);
            }
        }
    }

    public String getContentTemplate() {
        return contentTemplate;
    }

    public String getSubject() {
        return subject;
    }
}
