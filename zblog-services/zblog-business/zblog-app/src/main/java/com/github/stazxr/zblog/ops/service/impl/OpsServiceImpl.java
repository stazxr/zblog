package com.github.stazxr.zblog.ops.service.impl;

import com.github.stazxr.zblog.ops.domain.dto.OpsDto;
import com.github.stazxr.zblog.ops.domain.vo.OpsVo.*;
import com.github.stazxr.zblog.ops.mapper.OpsMapper;
import com.github.stazxr.zblog.ops.service.OpsService;
import com.github.stazxr.zblog.ops.guard.VisitorGuard;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

@Service
@RequiredArgsConstructor
public class OpsServiceImpl implements OpsService {
    private final OpsMapper mapper;
    private final VisitorGuard guard;

    @Override
    public Inbox inbox(int page, boolean unread) {
        Assert.isTrue(page > 0 && page <= 100000, "页码无效");
        Long id = SecurityUtils.getLoginId();
        return new Inbox(mapper.inbox(id, unread, (page - 1) * 20), mapper.unread(id));
    }

    @Override
    public long unread() {
        return mapper.unread(SecurityUtils.getLoginId());
    }

    @Override
    public boolean mark(OpsDto.Read dto) {
        mapper.mark(SecurityUtils.getLoginId(), dto);
        return true;
    }

    @Override
    public boolean publish(OpsDto.Notice dto) {
        mapper.notifyUsers("公告", dto.getTitle().trim(), dto.getContent().trim(), SecurityUtils.getLoginId());
        return true;
    }

    @Override
    public Access access() {
        Rule rule = mapper.rule();
        return new Access(rule == null ? new Rule() : rule, mapper.blocks(), guard.denied(), guard.throttled(), guard.degraded());
    }

    @Override
    @Transactional
    public boolean saveRule(OpsDto.Rule dto) {
        long editor = SecurityUtils.getLoginId();
        mapper.initRule(editor);
        Assert.state(mapper.updateRule(dto, editor) == 1, "策略已变更，请刷新后重试");
        mapper.notifyUsers("防护", "访客防刷策略已调整", dto.getEnabled() ?
                "每个 IP 每 " + dto.getSeconds() + " 秒最多 " + dto.getRequests() + " 次请求。" : "已关闭防刷，黑名单仍生效。", editor);
        return true;
    }

    @Override
    @Transactional
    public boolean block(OpsDto.Block dto) {
        long editor = SecurityUtils.getLoginId();
        mapper.block(VisitorGuard.normalize(dto.getIp()), dto, editor);
        mapper.notifyUsers("防护", "访客黑名单已更新", "已添加或更新一条 IP 规则。", editor);
        return true;
    }

    @Override
    @Transactional
    public boolean unblock(OpsDto.Ip dto) {
        if (mapper.unblock(VisitorGuard.normalize(dto.getIp())) == 0) return false;
        mapper.notifyUsers("防护", "访客限制已解除", "已移除一条 IP 规则。", SecurityUtils.getLoginId());
        return true;
    }
}
