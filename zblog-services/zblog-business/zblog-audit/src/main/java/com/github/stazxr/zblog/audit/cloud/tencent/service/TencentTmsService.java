package com.github.stazxr.zblog.audit.cloud.tencent.service;

import com.tencentcloudapi.tms.v20201229.models.TextModerationResponse;

/**
 * 腾讯云 TMS 内容审核服务
 *
 * @author SunTao
 * @since 2026-07-03
 */
public interface TencentTmsService {
    /** 调用腾讯云文本审核。 */
    TextModerationResponse moderateText(String content, String bizType);
}
