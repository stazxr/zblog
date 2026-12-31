package com.github.stazxr.zblog.ops.service.impl;

import com.github.stazxr.zblog.ops.mapper.CenterMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class SampleHistory {
    private static final Logger log = LoggerFactory.getLogger(SampleHistory.class);
    private final CenterMapper db;

    public SampleHistory(CenterMapper db) {
        this.db = db;
    }

    @Around("execution(* com.github.stazxr.zblog.ranking.api.RankingApi+.snapshot(..))")
    public Object record(ProceedingJoinPoint point) throws Throwable {
        String result = "失败";
        try {
            Object value = point.proceed();
            result = "成功";
            return value;
        } finally {
            try {
                db.log("sample",0,result,"文章统计采样",0);
            } catch (RuntimeException e) {
                log.warn("采样日志写入失败",e);
            }
        }
    }
}
