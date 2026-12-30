package com.github.stazxr.zblog.ops;

import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 验证运维映射文件能从模块类路径加载并绑定接口。 */
class OpsMapperTest {
    @Test
    void loadMapperResources() throws Exception {
        Configuration configuration = new Configuration();
        for (String name : new String[]{"CenterMapper", "OpsMapper", "OpsBackupMapper", "OpsBlockMapper", "ResourceStateMapper"}) {
            String path = "mapper/" + name + ".xml";
            try (InputStream input = getClass().getClassLoader().getResourceAsStream(path)) {
                assertNotNull(input, path);
                new XMLMapperBuilder(input, configuration, path, configuration.getSqlFragments()).parse();
                assertTrue(configuration.hasMapper(Class.forName("com.github.stazxr.zblog.ops.mapper." + name)));
            }
        }
    }
}
