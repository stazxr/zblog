package com.github.stazxr.zblog.foundation.props.database;

import com.github.stazxr.zblog.foundation.props.datasource.PropsDriverManagerDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.mock.env.MockEnvironment;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.*;

/** 启动开关、重复配置以及超时校验不依赖真实数据库。 */
class BootstrapPropertiesTest {
    @Test
    void disabledSourceNeverLoadsDriver(@TempDir Path dir) throws Exception {
        String previous = System.getProperty("zblog.config.path");
        try {
            System.setProperty("zblog.config.path", dir.toString());
            Files.write(dir.resolve("props-config.properties"), Collections.singletonList("zblog.props.enabled=false"));
            assertTrue(new DatabasePropertySource("test").getSource().isEmpty());
            Files.write(dir.resolve("props-config.properties"), Collections.singletonList("zblog.props.enabled=true"));
            assertThrows(IllegalStateException.class, () -> new DatabasePropertySource("test"));
            try (GenericApplicationContext context = new GenericApplicationContext()) {
                context.setEnvironment(new MockEnvironment().withProperty("zblog.props.enabled", "false"));
                new DatabasePropertySourceInitializer().initialize(context);
                assertFalse(context.getEnvironment().getPropertySources().contains("databaseProperties"));
            }
        } finally {
            if (previous == null) {
                System.clearProperty("zblog.config.path");
            } else {
                System.setProperty("zblog.config.path", previous);
            }
        }
    }

    @Test
    void rejectsDuplicatesAndInvalidTimeouts() {
        Map<String, Object> values = new HashMap<>();
        DatabasePropertySource.addProperty(values, "flag", "true");
        assertEquals(Boolean.TRUE, values.get("flag"));
        assertThrows(IllegalStateException.class, () -> DatabasePropertySource.addProperty(values, " flag ", "false"));
        assertThrows(IllegalStateException.class, () -> DatabasePropertySource.addProperty(values, " ", "v"));
        Properties props = new Properties();
        props.setProperty("zblog.props.connect-timeout-ms", "0");
        assertThrows(IllegalArgumentException.class, () -> PropsDriverManagerDataSource.timeout(props, "connect-timeout-ms", 5000));
    }
}
