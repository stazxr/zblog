package com.github.stazxr.zblog.base.domain.vo;

import com.github.stazxr.zblog.base.domain.dto.MailConfigDto;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

/**
 * 邮件配置及发送记录信息
 *
 * @author SunTao
 * @since 2026-12-20
 */
@Getter
@Setter
@ApiModel("邮件配置及发送记录VO")
public class MailCenterVo {
    public static class TestResult {
        private boolean success;
        private String message;

        public TestResult() {
        }

        public TestResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public void setSuccess(boolean success) {
            this.success = success;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }

    public static class Config {
        private MailConfigDto form;

        private boolean configured;

        private boolean encrypted;

        private boolean stored;

        public MailConfigDto getForm() {
            return form;
        }

        public void setForm(MailConfigDto form) {
            this.form = form;
        }

        public boolean isConfigured() {
            return configured;
        }

        public void setConfigured(boolean configured) {
            this.configured = configured;
        }

        public boolean isEncrypted() {
            return encrypted;
        }

        public void setEncrypted(boolean encrypted) {
            this.encrypted = encrypted;
        }

        public boolean isStored() {
            return stored;
        }

        public void setStored(boolean stored) {
            this.stored = stored;
        }
    }

    @Data
    public static class Delivery {
        private String id;

        private String recipient;

        private String category;

        private String result;

        private String detail;

        private String parentId;

        private String created;
        private boolean retryable;
    }
}
