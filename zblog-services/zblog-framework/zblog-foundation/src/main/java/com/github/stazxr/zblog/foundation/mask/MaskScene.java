package com.github.stazxr.zblog.foundation.mask;

/**
 * 字段脱敏场景
 *
 * @author SunTao
 * @since 2026-12-21
 */
public enum MaskScene {
    /** 仅日志 */
    LOG,
    /** 仅接口响应 */
    RESPONSE,
    /** 日志和接口响应 */
    ALL
}
