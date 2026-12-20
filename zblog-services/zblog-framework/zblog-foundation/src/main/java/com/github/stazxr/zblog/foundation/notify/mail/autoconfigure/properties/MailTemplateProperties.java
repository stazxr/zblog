package com.github.stazxr.zblog.foundation.notify.mail.autoconfigure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 邮件模板公共参数配置
 *
 * @author SunTao
 * @since 2026-01-16
 */
@ConfigurationProperties(prefix = MailTemplateProperties.MAIL_TEMPLATE_PREFIX)
public class MailTemplateProperties {
    static final String MAIL_TEMPLATE_PREFIX = "zblog.base.mail.template";

    /**
     * 发件人站点配置
     */
    private Website website = new Website();

    public Website getWebsite() {
        return website;
    }

    public void setWebsite(Website website) {
        this.website = website;
    }

    public static class Website {
        /**
         * 站点名称
         */
        private String name = "Z-BLOG";

        /**
         * 站点地址
         */
        private String url = "http://localhost:31945";

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }
}
