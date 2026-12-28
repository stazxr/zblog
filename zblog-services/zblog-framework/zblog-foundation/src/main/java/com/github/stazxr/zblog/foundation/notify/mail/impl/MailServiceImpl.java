package com.github.stazxr.zblog.foundation.notify.mail.impl;

import com.github.stazxr.zblog.foundation.notify.mail.MailErrorCode;
import com.github.stazxr.zblog.foundation.notify.mail.MailException;
import com.github.stazxr.zblog.foundation.notify.mail.MailReceiver;
import com.github.stazxr.zblog.foundation.notify.mail.MailService;
import com.github.stazxr.zblog.util.StringUtils;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;

import javax.mail.MessagingException;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.net.MalformedURLException;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;

/**
 * JavaEmail发送邮件接口API实现
 *
 * @author SunTao
 * @since 2020-11-14
 */
public class MailServiceImpl implements MailService {

    private final JavaMailSender javaMailSender;

    public MailServiceImpl(JavaMailSender javaMailSender) {
        this.javaMailSender = javaMailSender;
    }

    /**
     * 发送普通文本邮件
     *
     * @param receive 收件人
     * @param subject 主题
     * @param content 内容
     */
    @Override
    public void sendSimpleMail(MailReceiver receive, String subject, String content) {
        send(receive, subject, content, false, null, null);
    }

    /**
     * 发送普通HTML邮件
     *
     * @param receive 收件人
     * @param subject 主题
     * @param content 内容
     */
    @Override
    public void sendHtmlMail(MailReceiver receive, String subject, String content) {
        send(receive, subject, content, true, null, null);
    }

    /**
     * 发送带图片的Html邮件
     *
     * @param receive 收件人
     * @param subject 主题
     * @param content 内容
     * @param images  每张图片提供 cid 和 path 两个字段
     */
    @Override
    public void sendHtmlMailWithImg(MailReceiver receive, String subject, String content, List<Map<String, String>> images) {
        send(receive, subject, content, true, images, null);
    }

    /**
     * 发送带附件的邮件
     *
     * @param receive 收件人
     * @param subject 主题
     * @param content 内容
     * @param files   文件路径
     */
    @Override
    public void sendAttachmentMail(MailReceiver receive, String subject, String content, List<String> files) {
        send(receive, subject, content, true, null, files);
    }

    /**
     * 设置收件人、抄送和密送地址
     *
     * @param receive 接收方
     * @param helper  MimeMessageHelper
     * @throws MessagingException e
     */
    private void setReceive(MailReceiver receive, MimeMessageHelper helper) throws MessagingException {
        helper.setTo(addresses(receive.to()));
        if (StringUtils.isNotBlank(receive.cc())) {
            helper.setCc(addresses(receive.cc()));
        }
        if (StringUtils.isNotBlank(receive.bcc())) {
            helper.setBcc(addresses(receive.bcc()));
        }
    }

    private InternetAddress[] addresses(String value) throws MessagingException {
        checkHeader(value);
        InternetAddress[] addresses = InternetAddress.parse(value, true);
        if (addresses.length == 0) {
            throw new MessagingException("缺少邮件地址");
        }
        for (InternetAddress address : addresses) {
            address.validate();
        }
        return addresses;
    }

    private void checkHeader(String value) {
        if (StringUtils.isBlank(value) || value.contains("\r") || value.contains("\n")) {
            throw new IllegalArgumentException("邮件头为空或包含换行符");
        }
    }

    /** 发送失败保留原始异常，避免因自动重试导致重复投递。 */
    private void send(MailReceiver receive, String subject, String content, boolean html,
                      List<Map<String, String>> images, List<String> files) {
        try {
            checkHeader(subject);
            if (StringUtils.isBlank(content)) {
                throw new IllegalArgumentException("邮件正文不能为空");
            }
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            setReceive(receive, helper);
            helper.setSubject(subject);
            helper.setText(content, html);
            if (images != null) {
                Set<String> ids = new HashSet<>();
                for (Map<String, String> image : images) {
                    String cid = image.get("cid");
                    checkHeader(cid);
                    if (!ids.add(cid)) {
                        throw new IllegalArgumentException("内嵌图片标识重复");
                    }
                    helper.addInline(cid, getResourceFromPath(image.get("path")));
                }
            }
            if (files != null) {
                for (String file : files) {
                    Resource resource = getResourceFromPath(file);
                    String name = resource.getFilename();
                    checkHeader(name);
                    helper.addAttachment(name, resource);
                }
            }
            javaMailSender.send(message);
        } catch (Exception e) {
            throw new MailException(MailErrorCode.SMAILA000, e);
        }
    }

    private Resource getResourceFromPath(String path) throws MalformedURLException {
        if (StringUtils.isBlank(path)) {
            throw new IllegalArgumentException("邮件资源路径不能为空");
        }
        Resource resource = path.startsWith("http:") || path.startsWith("https:")
                ? new UrlResource(path) : new FileSystemResource(path);
        if (!resource.isReadable()) {
            throw new IllegalArgumentException("邮件资源不可读");
        }
        return resource;
    }
}
