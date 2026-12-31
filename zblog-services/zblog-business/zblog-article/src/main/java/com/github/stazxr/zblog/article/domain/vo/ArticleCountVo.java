package com.github.stazxr.zblog.article.domain.vo;

import io.swagger.annotations.ApiModel;

import java.io.Serializable;

/**
 * 文章数量统计
 *
 * 用于文章列表页各状态数量统计展示
 *
 * @author SunTao
 * @since 2023-01-03
 */
@ApiModel("文章数量统计")
public class ArticleCountVo implements Serializable {
    private static final long serialVersionUID = 1626944225703433965L;

    /**
     * 全部文章数量
     */
    private int totalCount;

    /**
     * 草稿箱数量
     */
    private int draftCount;

    /**
     * 私密文章数量
     */
    private int privateCount;

    /**
     * 已发布文章数量
     */
    private int publicCount;

    /**
     * 待审核数量
     */
    private int pendingAuditCount;

    /**
     * 待发布数量
     */
    private int pendingPublishCount;

    /**
     * 待处理数量（如审核不通过、待整改）
     */
    private int pendingDealCount;

    /**
     * 回收站数量
     */
    private int recycleCount;

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public int getDraftCount() {
        return draftCount;
    }

    public void setDraftCount(int draftCount) {
        this.draftCount = draftCount;
    }

    public int getPrivateCount() {
        return privateCount;
    }

    public void setPrivateCount(int privateCount) {
        this.privateCount = privateCount;
    }

    public int getPublicCount() {
        return publicCount;
    }

    public void setPublicCount(int publicCount) {
        this.publicCount = publicCount;
    }

    public int getPendingAuditCount() {
        return pendingAuditCount;
    }

    public void setPendingAuditCount(int pendingAuditCount) {
        this.pendingAuditCount = pendingAuditCount;
    }

    public int getPendingPublishCount() {
        return pendingPublishCount;
    }

    public void setPendingPublishCount(int pendingPublishCount) {
        this.pendingPublishCount = pendingPublishCount;
    }

    public int getPendingDealCount() {
        return pendingDealCount;
    }

    public void setPendingDealCount(int pendingDealCount) {
        this.pendingDealCount = pendingDealCount;
    }

    public int getRecycleCount() {
        return recycleCount;
    }

    public void setRecycleCount(int recycleCount) {
        this.recycleCount = recycleCount;
    }
}
