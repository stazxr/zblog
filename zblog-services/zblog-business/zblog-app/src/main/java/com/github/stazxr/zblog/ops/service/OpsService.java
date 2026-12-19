package com.github.stazxr.zblog.ops.service;

import com.github.stazxr.zblog.ops.domain.dto.OpsDto;
import com.github.stazxr.zblog.ops.domain.vo.OpsVo.*;

public interface OpsService {
    Inbox inbox(int page, boolean unread);
    long unread();
    boolean mark(OpsDto.Read dto);
    boolean publish(OpsDto.Notice dto);
    Access access();
    boolean saveRule(OpsDto.Rule dto);
    boolean block(OpsDto.Block dto);
    boolean unblock(OpsDto.Ip dto);
}
