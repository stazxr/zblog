package com.github.stazxr.zblog.ops.service.impl;

import com.github.stazxr.zblog.base.service.NoticeService;

import com.github.stazxr.zblog.ops.domain.dto.CenterDto;
import com.github.stazxr.zblog.ops.domain.vo.CenterVo.*;
import com.github.stazxr.zblog.ops.mapper.CenterMapper;
import com.github.stazxr.zblog.ops.service.CenterService;
import com.github.stazxr.zblog.base.operations.RankingService;
import com.github.stazxr.zblog.base.mapper.FileMapper;
import com.github.stazxr.zblog.base.domain.vo.FileVo;
import com.github.stazxr.zblog.base.service.FileService;
import com.github.stazxr.zblog.content.service.ArticleService;
import com.github.stazxr.zblog.foundation.file.handler.FileHandlerEnum;
import com.github.stazxr.zblog.foundation.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.util.Assert;
import java.io.InputStream;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class CenterServiceImpl implements CenterService {
    private final CenterMapper db;
    private final NoticeService notices;
    private final ArticleService articles;
    private final RankingService ranking;
    private final FileMapper files;
    private final FileService storage;
    private final TransactionTemplate tx;

    public List<Entry> jobs(CenterDto q) {
        if ("runs".equals(q.getFilter())) return db.logs(q);
        return db.jobs(q);
    }

    public List<Entry> logs(CenterDto q) {
        q.setFilter("files");
        return db.logs(q);
    }

    public Resources assets(CenterDto q) {
        q.setOwner(null);
        return new Resources(db.stats(), db.assets(q));
    }

    public List<Asset> library(CenterDto q) {
        q.setOwner(SecurityUtils.getLoginId());
        q.setFilter("library");
        return db.assets(q);
    }

    public List<Entry> refs(CenterDto q) { return db.refs(q.getId()); }
    public List<Seo> seo(CenterDto q) { return db.seo(q); }

    @Transactional
    public boolean meta(CenterDto q) {
        q.setOwner(SecurityUtils.getLoginId());
        Assert.state(db.meta(q)==1, "文章已变更或当前状态不可编辑，请刷新");
        db.online(q);
        return true;
    }

    @Scheduled(fixedDelay=30000, initialDelay=20000)
    public void publishDue() {
        for (Long id : db.due()) {
            try {
                tx.execute(status -> {
                    Job job = db.claim(id);
                    if (job != null) {
                        articles.publishScheduled(job.getArticleId(), job.getVersion());
                        Assert.state(db.done(id)==1, "任务已失效");
                        db.log("publish",id,"成功","文章 " + job.getArticleId(),0);
                    }
                    return null;
                });
            } catch (RuntimeException ex) {
                log.error("定时发布失败 {}",id,ex);
                if (db.fail(id)==1) {
                    db.log("publish",id,"失败",ex.getClass().getSimpleName(),0);
                    notices.notifyUsers("task","定时发布失败","任务 " + id + "，请在任务中心查看",0);
                }
            }
        }
    }

    public boolean retry(CenterDto q) {
        long uid=SecurityUtils.getLoginId(), id=q.getId();
        if ("sample".equals(q.getKind())) {
            Assert.notNull(db.failedSample(id),"未找到失败记录");
            db.log("retry",id,"重新采样","重新采集当前统计",uid);
            ranking.snapshot();
            return true;
        }
        return Boolean.TRUE.equals(tx.execute(status -> {
            Assert.state(db.retry(id)==1,"任务已变更或不允许重试");
            db.log("retry",id,"等待执行","重新加入发布队列",uid);
            return true;
        }));
    }

    public boolean inspect(CenterDto q) {
        long id=q.getId();
        FileVo file=files.selectFileDetailById(id);
        Assert.notNull(file,"文件记录不存在");
        String result;
        try (InputStream input=FileHandlerEnum.instance(file.getUploadType()).getFileStream(file.getFileAbsolutePath())) {
            result=input.read()>=0 ? "可读取" : "无法读取";
        } catch (Exception ex) {
            result="无法读取";
        }
        db.inspect(id,result);
        db.log("inspect",id,result,"检查存储对象首字节",SecurityUtils.getLoginId());
        return true;
    }

    private boolean recycle(long id,long uid) {
        if (db.lockFile(id)==null || db.trash(id)!=1) return false;
        db.log("trash",id,"成功","移入回收站",uid);
        return true;
    }

    @Transactional
    public boolean trash(CenterDto q) {
        Assert.state(recycle(q.getId(),SecurityUtils.getLoginId()),"资源已引用或仍在保护期");
        return true;
    }

    @Transactional
    public boolean restore(CenterDto q) {
        Assert.state(db.restore(q.getId())==1,"资源已恢复或不存在");
        db.log("restore",q.getId(),"成功","恢复资源",SecurityUtils.getLoginId());
        return true;
    }

    @Transactional
    public boolean purge(CenterDto q) {
        long id=q.getId();
        Assert.state(db.lockFile(id)!=null && db.expired(id)!=null && db.refs(id).isEmpty(),"需回收满30天且无引用");
        db.forget(id);
        db.log("purge",id,"成功","永久移除文件记录",SecurityUtils.getLoginId());
        storage.deleteFile(id);
        return true;
    }

    @Scheduled(cron="${ZBLOG_RECYCLE_CRON:-}")
    public void clean() {
        db.reconcile();
        int count=0;
        for (Long id:db.candidates()) {
            if (Boolean.TRUE.equals(tx.execute(status -> recycle(id,0)))) count++;
        }
        db.log("scan",0,"成功","回收 " + count + " 个文件",0);
        if (count>0) notices.notifyUsers("resource","资源清理完成","已移入回收站 " + count + " 个文件",0);
    }
}
