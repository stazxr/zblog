package com.github.stazxr.zblog.ops.service.impl;

import com.github.stazxr.zblog.ops.mapper.CenterMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class SampleHistory {
    private final CenterMapper db;

    @Around("execution(* com.github.stazxr.zblog.base.operations.RankingService.snapshot(..))")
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
