package com.github.stazxr.zblog.notification.api;

/** 业务模块站内通知入口，事务提交后投递 */
public interface NotificationApi {
    /**
     * 向具有通知权限的用户广播业务消息
     *
     * @param kind 消息分类
     * @param title 消息标题
     * @param content 消息正文
     * @param creatorId 创建用户编号，0 表示系统
     */
    void broadcast(String kind, String title, String content, long creatorId);

    /**
     * 仅向指定且具有通知权限的用户发送系统消息
     *
     * @param kind 消息分类
     * @param title 消息标题
     * @param content 消息正文
     * @param recipientId 收件用户编号
     * @param link 站内路径或 HTTPS 链接
     * @throws IllegalArgumentException 收件用户编号或链接无效
     */
    void notifyUser(String kind, String title, String content, long recipientId, String link);
}
