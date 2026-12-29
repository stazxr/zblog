package com.github.stazxr.zblog.foundation.sequence;

import com.github.stazxr.zblog.foundation.sequence.core.id.IdGeneratorImpl;
import com.github.stazxr.zblog.foundation.sequence.core.snowflake.SnowflakeSequenceGenerator;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("manual")
@Disabled("历史手工示例，运行前检查本机环境和文件路径")
public class IdGeneratorTest {
    @Test
    public void testIdGenerator() {
        SnowflakeSequenceGenerator snowflakeSequenceGenerator = new SnowflakeSequenceGenerator(0, 1);
        IdGeneratorImpl idGenerator = new IdGeneratorImpl();
        idGenerator.setSequenceGenerator(snowflakeSequenceGenerator);
        for (int i = 0; i < 100; i++) {
            System.out.println(idGenerator.generateId());
        }
    }
}
