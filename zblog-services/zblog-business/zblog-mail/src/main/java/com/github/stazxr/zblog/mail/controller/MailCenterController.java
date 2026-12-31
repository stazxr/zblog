package com.github.stazxr.zblog.mail.controller;

import com.github.stazxr.zblog.mail.domain.dto.MailConfigDto;
import com.github.stazxr.zblog.mail.domain.vo.MailCenterVo.*;
import com.github.stazxr.zblog.mail.service.MailCenterService;
import com.github.stazxr.zblog.mail.service.MailDeliveryService;
import com.github.stazxr.zblog.mail.service.MailSendService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.router.*;
import com.github.stazxr.zblog.log.annotation.IgnoreLog;
import com.github.stazxr.zblog.log.annotation.Log;
import io.swagger.annotations.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import javax.validation.groups.Default;
import javax.validation.Valid;

/**
 * 邮件配置及发送记录管理
 *
 * @author SunTao
 * @since 2026-12-20
 */
@RestController
@RequestMapping("/api/mailCenter")
@Api(value = "MailCenterController", tags = { "邮件配置及发送记录管理" })
public class MailCenterController {
    private final MailCenterService mailCenterService;

    private final MailSendService mailSendService;

    private final MailDeliveryService mailDeliveryService;

    public MailCenterController(MailCenterService mailCenterService,
            MailSendService mailSendService,
            MailDeliveryService mailDeliveryService) {
        this.mailCenterService = mailCenterService;
        this.mailSendService = mailSendService;
        this.mailDeliveryService = mailDeliveryService;
    }

    /**
     * 查询邮件配置（授权码脱敏）
     *
     * @return Config
     */
    @GetMapping("/detail")
    @ApiOperation("查看邮件配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看邮件配置", code = "MAILQ001")
    public Config queryMailConfig() {
        return mailCenterService.queryMailConfig();
    }

    /**
     * 保存邮件配置
     *
     * @return Config
     */
    @Log
    @PostMapping("/save")
    @ApiOperation("保存邮件配置")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "保存邮件配置", code = "MAILU001")
    public Config saveMailConfig(@RequestBody @Validated({Default.class, MailConfigDto.Save.class}) MailConfigDto mailConfigDto) {
        return mailCenterService.saveMailConfig(mailConfigDto);
    }

    /**
     * 测试邮件连接
     *
     * @return mailConfigDto 邮件配置
     */
    @IgnoreLog
    @PostMapping("/check")
    @ApiOperation("测试邮件连接")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "测试邮件连接", code = "MAILT001")
    @RateLimit(count = 3, time = 60, enableApi = false, enableIp = true)
    public TestResult testMailConnection(@RequestBody @Valid MailConfigDto mailConfigDto) {
        return verify(mailConfigDto, false);
    }

    /**
     * 发送测试邮件
     *
     * @return mailConfigDto 邮件配置
     */
    @IgnoreLog
    @PostMapping("/test")
    @ApiOperation("发送测试邮件")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "发送测试邮件", code = "MAILT002")
    @RateLimit(count = 3, time = 60, enableApi = false, enableIp = true)
    public TestResult sendTestMail(@RequestBody @Valid MailConfigDto mailConfigDto) {
        return verify(mailConfigDto, true);
    }

    /**
     * 查看邮件记录
     *
     * @return List<Delivery>
     */
    @IgnoreLog
    @GetMapping("/history")
    @ApiOperation("查看邮件记录")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "查看邮件记录", code = "MAILQ002")
    public List<Delivery> queryMailDeliveryList(@RequestParam("page") int page) {
        return mailDeliveryService.queryMailDeliveryList(page);
    }

    /**
     * 重试失败邮件
     *
     * @return List<Delivery>
     */
    @IgnoreLog
    @PostMapping("/retry")
    @ApiOperation("重试失败邮件")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "重试失败邮件", code = "MAILU002")
    @RateLimit(count = 3, time = 60, enableApi = false, enableIp = true)
    public String retryMail(@RequestBody @Valid MailConfigDto mailConfigDto) {
        return mailSendService.retryMail(mailConfigDto.getId());
    }

    private TestResult verify(MailConfigDto mailConfigDto, boolean send) {
        try {
            return new TestResult(true, send ? mailSendService.sendTestMail(mailConfigDto) : mailSendService.testMailConnection(mailConfigDto));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            String reason = ex.getMessage();
            if (reason != null && reason.matches("[\\p{IsHan}A-Z_ ，。0-9]{1,90}")) {
                return new TestResult(false, reason);
            }
            return new TestResult(false, "请检查邮箱地址、SMTP 账号和连接设置");
        } catch (org.springframework.mail.MailException ex) {
            return new TestResult(false, "测试邮件发送失败，请先测试连接，再核对发件人和收件人地址");
        }
    }
}
