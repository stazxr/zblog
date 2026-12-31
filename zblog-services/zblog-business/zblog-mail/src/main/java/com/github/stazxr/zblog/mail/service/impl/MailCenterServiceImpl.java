package com.github.stazxr.zblog.mail.service.impl;

import com.github.stazxr.zblog.mail.domain.dto.MailConfigDto;
import com.github.stazxr.zblog.mail.domain.vo.MailCenterVo.Config;
import com.github.stazxr.zblog.mail.mapper.MailCenterMapper;
import com.github.stazxr.zblog.mail.service.MailCenterService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import com.github.stazxr.zblog.foundation.encryption.secret.SecretService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import javax.mail.internet.InternetAddress;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 邮件配置管理业务实现层
 *
 * @author SunTao
 * @since 2026-12-20
 */
@Service
public class MailCenterServiceImpl implements MailCenterService {
    private static final List<String> HOSTS = Arrays.asList(
        "smtp.qq.com",
        "smtp.163.com",
        "smtp.126.com",
        "smtp.exmail.qq.com",
        "smtp.qiye.aliyun.com",
        "smtp.gmail.com",
        "smtp.office365.com",
        "smtp-mail.outlook.com"
    );

    private final MailCenterMapper mailCenterMapper;

    private final SecretService secretService;

    private final ObjectMapper objectMapper;

    public MailCenterServiceImpl(MailCenterMapper mailCenterMapper,
            SecretService secretService,
            ObjectMapper objectMapper) {
        this.mailCenterMapper = mailCenterMapper;
        this.secretService = secretService;
        this.objectMapper = objectMapper;
    }

    @Value("${ZBLOG_MAIL_HOSTS:}")
    private String customHosts;

    /**
     * 读取当前生效的邮件配置，授权码保持密文
     *
     * @return MailConfigDto
     */
    @Override
    public MailConfigDto getCurrentMailConfig() {
        String body = mailCenterMapper.selectMailConfig();
        if (body != null) {
            try {
                return objectMapper.readValue(body, MailConfigDto.class);
            } catch (IOException e) {
                throw new IllegalStateException("邮件配置无法读取");
            }
        }

        MailConfigDto mailConfigDto = new MailConfigDto();
        mailConfigDto.setVersion(0);
        mailConfigDto.setEnabled(false);
        return mailConfigDto;
    }

    /**
     * 查询邮件配置（授权码脱敏）
     *
     * @return Config
     */
    @Override
    public Config queryMailConfig() {
        MailConfigDto mailConfigDto = getCurrentMailConfig();
        Config mailConfigVo = new Config();
        mailConfigVo.setStored(mailConfigDto.getVersion() > 0);
        mailConfigVo.setEncrypted(true);
        mailConfigVo.setConfigured(StringUtils.hasText(mailConfigDto.getPassword()));
        mailConfigDto.setPassword(null);
        mailConfigVo.setForm(mailConfigDto);
        return mailConfigVo;
    }

    @Override
    public void validateMailAddress(String value) {
        try {
            InternetAddress parsed = new InternetAddress(value, true);
            parsed.validate();
            Assert.isTrue(value.equals(parsed.getAddress()) && !parsed.isGroup(), "邮箱格式不正确");
        } catch (Exception ex) {
            throw new IllegalArgumentException("邮箱格式不正确");
        }
    }

    private String buildPasswordContext(MailConfigDto mailConfigDto) {
        return "smtp|" + mailConfigDto.getHost() + "|" + mailConfigDto.getPort() + "|" + mailConfigDto.getMode() + "|" + mailConfigDto.getUsername();
    }

    @Override
    public String decryptMailPassword(MailConfigDto mailConfigDto) {
        if (mailConfigDto.getVersion() == 0) {
            return null;
        }
        return mailConfigDto.getPassword() == null ? null : secretService.decrypt("mail", mailConfigDto.getPassword(), buildPasswordContext(mailConfigDto));
    }

    @Override
    public String validateAndResolvePassword(MailConfigDto mailConfigDto) {
        MailConfigDto currentConfig = getCurrentMailConfig();
        Assert.state(java.util.Objects.equals(currentConfig.getVersion(), mailConfigDto.getVersion()), "配置已更新，请重新读取");
        String host = mailConfigDto.getHost() == null ? "" : mailConfigDto.getHost().trim().toLowerCase(Locale.ROOT);
        mailConfigDto.setHost(host);
        Assert.isTrue(host.matches("[a-z0-9.-]+") && (HOSTS.contains(host)
                        || Arrays.asList(customHosts.toLowerCase(Locale.ROOT).split(",")).contains(host)),
                "自定义 SMTP 服务器需加入 ZBLOG_MAIL_HOSTS");
        Assert.isTrue(mailConfigDto.getPort() > 0 && mailConfigDto.getPort() <= 65535, "端口无效");
        Assert.isTrue("SSL".equals(mailConfigDto.getMode()) || "STARTTLS".equals(mailConfigDto.getMode()), "请选择加密方式");
        Assert.isTrue(mailConfigDto.getName() == null || !mailConfigDto.getName().matches("(?s).*[\\r\\n].*"), "发件人名称无效");
        validateMailAddress(mailConfigDto.getAddress());
        if (!mailConfigDto.isAuth()) {
            return null;
        }
        Assert.hasText(mailConfigDto.getUsername(), "请输入 SMTP 账号");
        if (StringUtils.hasText(mailConfigDto.getPassword())) {
            return mailConfigDto.getPassword();
        }
        Assert.isTrue(buildPasswordContext(currentConfig).equals(buildPasswordContext(mailConfigDto)), "更换连接参数后请重新填写授权码");
        String password = decryptMailPassword(currentConfig);
        Assert.hasText(password, "请填写邮箱授权码");
        return password;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Config saveMailConfig(MailConfigDto mailConfigDto) {
        String password = validateAndResolvePassword(mailConfigDto);
        mailConfigDto.setPassword(password == null ? null : secretService.encrypt("mail", password, buildPasswordContext(mailConfigDto)));
        mailConfigDto.setRecipient(null);
        mailConfigDto.setId(null);
        long userId = SecurityUtils.getLoginId();
        mailCenterMapper.initMailConfig(userId);
        String body;
        try {
            body = objectMapper.writeValueAsString(mailConfigDto);
        } catch (IOException e) {
            throw new IllegalStateException("邮件配置保存失败");
        }
        Assert.state(mailCenterMapper.updateMailConfig(body, mailConfigDto.getVersion(), userId) == 1, "配置已变更，请刷新");
        return queryMailConfig();
    }
}
