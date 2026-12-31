package com.github.stazxr.zblog.governance.domain.dto;

import com.github.stazxr.zblog.log.domain.dto.LogQueryDto;

/** 按已查询的筛选范围删除日志，服务端额外校验起止时间及删除上限。 */
public class LogDeleteDto extends LogQueryDto {
    private static final long serialVersionUID = 1L;
}
