package com.github.stazxr.zblog.barrage.api;

import com.github.stazxr.zblog.barrage.api.model.BarrageActor;
import com.github.stazxr.zblog.barrage.api.model.PublishedBarrage;

import java.util.List;

/** 弹幕对外服务 */
public interface BarrageApi {
    /** 查询最近审核通过的弹幕 */
    List<PublishedBarrage> queryBarrageMessageList();

    /** 审核并保存弹幕，审核通过后发布事件 */
    void addBarrageMessage(BarrageActor actor, String content);

    /** 点赞已发布弹幕，重复点赞返回 false */
    boolean likeBarrageMessage(BarrageActor actor, Long barrageMessageId);
}
