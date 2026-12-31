package com.github.stazxr.zblog.comment.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 评论用户VO
 *
 * @author SunTao
 * @since 2026-09-07
 */
@ApiModel("评论用户VO")
public class CommentUserVo implements Serializable {
    private static final long serialVersionUID = 5542322220751629988L;

    /**
     * 用户标识
     *
     * 登录用户：userId 转字符串
     * 访客：visitorId
     */
    @ApiModelProperty("用户标识")
    private String id;

    /**
     * 昵称
     */
    @ApiModelProperty("用户昵称")
    private String nickname;

    /**
     * 头像
     */
    @ApiModelProperty("用户头像")
    private String avatar;

    /**
     * 用户网站
     */
    @ApiModelProperty("用户网站")
    private String website;

    /**
     * 是否访客
     */
    @ApiModelProperty("是否访客")
    private Integer userType;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public Integer getUserType() {
        return userType;
    }

    public void setUserType(Integer userType) {
        this.userType = userType;
    }
}
