package com.github.stazxr.zblog.visitor.api;

import com.github.stazxr.zblog.visitor.api.model.VisitorIdentity;
import com.github.stazxr.zblog.visitor.api.model.VisitorRequest;

import java.time.LocalDateTime;
import java.util.List;

/** 访客资料与访问统计 */
public interface VisitorApi {
    /** 查询公开资料，访客未登记时返回 null */
    VisitorIdentity findIdentity(String visitorId);

    /** 登记访客，保留首次绑定的用户 */
    void recordVisitor(VisitorRequest request);

    /** 记录单次页面访问 */
    void recordVisitorLog(VisitorRequest request);

    /** 按时间倒序返回指定条数的最近访问时间 */
    List<LocalDateTime> recentVisits(int limit);
}
