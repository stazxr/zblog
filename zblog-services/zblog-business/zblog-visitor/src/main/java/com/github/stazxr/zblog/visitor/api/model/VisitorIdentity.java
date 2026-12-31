package com.github.stazxr.zblog.visitor.api.model;

/** 访客展示资料 */
public class VisitorIdentity {
    private String visitorId;
    private String nickname;
    private String avatar;

    public String getVisitorId() {
        return visitorId;
    }

    public void setVisitorId(String visitorId) {
        this.visitorId = visitorId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
}
