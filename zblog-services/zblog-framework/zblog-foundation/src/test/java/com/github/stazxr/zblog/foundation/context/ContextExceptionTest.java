package com.github.stazxr.zblog.foundation.context;

import com.github.stazxr.zblog.foundation.context.exception.ContextErrorCode;
import com.github.stazxr.zblog.foundation.context.exception.ContextException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("manual")
@Disabled("历史手工示例，运行前检查本机环境和文件路径")
public class ContextExceptionTest {
    @Test
    public void testThrowException1() {
        throw new ContextException(ContextErrorCode.ZCXT001);
    }

    @Test
    public void testThrowException2() {
        throw new ContextException(ContextErrorCode.ZCXT001, new RuntimeException("测试"));
    }
}
