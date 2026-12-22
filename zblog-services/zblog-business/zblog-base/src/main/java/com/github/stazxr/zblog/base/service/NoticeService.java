package com.github.stazxr.zblog.base.service;

import com.github.stazxr.zblog.base.domain.dto.NoticeDto;
import com.github.stazxr.zblog.base.mapper.NoticeMapper;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 站内通知。发送事务提交后再投递，接收人只能更新自己的回执。 */
@Service
public class NoticeService {
    private final NoticeMapper noticeMapper;
    private final ApplicationEventPublisher publisher;

    public NoticeService(NoticeMapper noticeMapper, ApplicationEventPublisher publisher) {
        this.noticeMapper = noticeMapper;
        this.publisher = publisher;
    }

    public Map<String, Object> inbox(int page, boolean unread) {
        long uid = SecurityUtils.getLoginId();
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("items", noticeMapper.inbox(uid, unread, offset(page)));
        result.put("unread", noticeMapper.unread(uid));
        return result;
    }

    public boolean mark(NoticeDto.Read dto) {
        if (dto.isConfirm() && dto.isThrough()) {
            return false;
        }
        int updated = noticeMapper.mark(SecurityUtils.getLoginId(), dto.getId(), dto.isThrough(), dto.isConfirm());
        return !dto.isConfirm() || updated > 0;
    }

    @Transactional
    public long publish(NoticeDto dto) {
        String link = dto.getLink() == null ? "" : dto.getLink().trim();
        if (!link.isEmpty() && !isAllowedLink(link)) {
            throw new IllegalArgumentException("公告链接无效");
        }
        return create("公告", dto.getTitle().trim(), dto.getContent().trim(), SecurityUtils.getLoginId(), link, dto.isRequireAck());
    }

    static boolean isAllowedLink(String link) {
        try {
            URI uri = URI.create(link);
            return !link.contains("\\") && ((link.startsWith("/") && !link.startsWith("//"))
                    || ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null));
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    @Transactional
    public void notifyUsers(String kind, String title, String content, long uid) {
        create(kind, title, content, uid, "", false);
    }

    private long create(String kind, String title, String content, long uid, String link, boolean requireAck) {
        Map<String, Object> notice = new LinkedHashMap<>();
        notice.put("kind", kind);
        notice.put("title", title);
        notice.put("content", content);
        notice.put("uid", uid);
        notice.put("link", link);
        notice.put("requireAck", requireAck);
        noticeMapper.insert(notice);
        long id = ((Number) notice.get("id")).longValue();
        publisher.publishEvent(new Delivery(id));
        return id;
    }

    @Transactional
    public boolean retry(long id) {
        if (noticeMapper.retry(id) != 1) {
            return false;
        }
        publisher.publishEvent(new Delivery(id));
        return true;
    }

    public List<Map<String, Object>> reports(int page) {
        return noticeMapper.reports(offset(page));
    }

    public List<Map<String, Object>> recipients(long id, int page, String state) {
        return noticeMapper.recipients(id, state, offset(page));
    }

    private int offset(int page) {
        if (page < 1 || page > 100000) {
            throw new IllegalArgumentException("页码无效");
        }
        return (page - 1) * 20;
    }

    static final class Delivery {
        final long id;

        Delivery(long id) {
            this.id = id;
        }
    }
}
