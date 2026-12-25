package com.github.stazxr.zblog.base.service;

import com.github.stazxr.zblog.base.domain.dto.NoticeDto;
import java.util.List;
import java.util.Map;

/** 站内通知。发送事务提交后再投递，接收人只能更新自己的回执。 */
public interface NoticeService {
    /** 分页查询当前用户的收件箱。 */
    Map<String, Object> inbox(int page, boolean unread);

    /** 更新本人阅读或确认状态。 */
    boolean mark(NoticeDto.Read dto);

    /** 发布通知并在事务提交后投递。 */
    long publish(NoticeDto dto);

    /** 向指定用户发送站内通知。 */
    void notifyUsers(String kind, String title, String content, long uid);

    /** 向指定用户投递包含业务入口的站内通知。 */
    void notifyUsers(String kind, String title, String content, long uid, String link);

    /** 重新投递失败通知。 */
    boolean retry(long id);

    /** 分页查询通知发送统计。 */
    List<Map<String, Object>> reports(int page);

    /** 按回执状态查询接收人。 */
    List<Map<String, Object>> recipients(long id, int page, String state);

    /** 事务提交后传递通知编号。 */
    static final class Delivery {
        final long id;

        public Delivery(long id) {
            this.id = id;
        }
    }
}
