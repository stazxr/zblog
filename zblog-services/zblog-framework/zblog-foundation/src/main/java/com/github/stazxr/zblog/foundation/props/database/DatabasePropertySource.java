package com.github.stazxr.zblog.foundation.props.database;

import com.github.stazxr.zblog.foundation.props.datasource.PropsDriverManagerDataSource;
import com.github.stazxr.zblog.util.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.lang.NonNull;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * 自定义的属性源，从数据库加载配置数据。
 *
 * @author SunTao
 * @since 2024-07-22
 */
public class DatabasePropertySource extends PropertySource<Map<String, Object>> {
    private static final Logger log = LoggerFactory.getLogger(DatabasePropertySource.class);

    /**
     * 配置信息
     */
    private final Properties config = new Properties();

    /**
     * Spring JDBC Template
     */
    private JdbcTemplate jdbcTemplate;

    private static final String PROPS_FILE = "props-config.properties";

    /**
     * 创建属性源。
     *
     * @param name 属性源名称
     */
    public DatabasePropertySource(String name) {
        super(name, new HashMap<>());
        loadConfigFile();
        String enabled = config.getProperty("zblog.props.enabled", "false").trim();
        if ("false".equalsIgnoreCase(enabled)) {
            return;
        }
        if (!"true".equalsIgnoreCase(enabled)) {
            throw new IllegalStateException("zblog.props.enabled 只能为 true 或 false");
        }
        for (String key : new String[]{"db-driver", "db-url", "load-sql"}) {
            if (StringUtils.isBlank(config.getProperty("zblog.props." + key))) {
                throw new IllegalStateException(PROPS_FILE + " 缺少 zblog.props." + key);
            }
        }
        initJdbcTemplate();
        initSource();
    }

    /**
     * 加载配置文件。
     *
     * <p>优先从外部配置目录加载，外部配置不存在时从 classpath 加载。
     *
     * <p>生产环境：
     * /appuser/config/props-config.properties
     *
     * <p>开发环境：
     * classpath:/props-config.properties
     */
    private void loadConfigFile() {
        String externalConfigPath = System.getProperty("zblog.config.path");

        try {
            InputStream is = null;

            // 优先加载外部配置文件
            if (externalConfigPath != null && !externalConfigPath.trim().isEmpty()) {
                File file = new File(externalConfigPath, PROPS_FILE);
                if (file.exists() && file.isFile()) {
                    log.info("Loading external config file [{}]", file.getAbsolutePath());
                    is = Files.newInputStream(file.toPath());
                } else {
                    log.warn("外部启动配置不存在，将尝试从 classpath 加载: {}", file.getAbsolutePath());
                }
            }

            // 外部配置不存在时，从 classpath 加载
            if (is == null) {
                log.info("Loading classpath config file [{}]", PROPS_FILE);
                is = this.getClass().getClassLoader().getResourceAsStream(PROPS_FILE);
            }

            if (is == null) {
                throw new FileNotFoundException("Config file not found: " + PROPS_FILE);
            }

            try (InputStream inputStream = is) {
                config.load(inputStream);
            }
        } catch (Exception e) {
            throw new IllegalStateException("无法加载启动配置 " + PROPS_FILE + "，请检查 zblog.config.path 或 classpath", e);
        }
    }

    private void initJdbcTemplate() {
        jdbcTemplate = new JdbcTemplate(new PropsDriverManagerDataSource(config));
        jdbcTemplate.setQueryTimeout(PropsDriverManagerDataSource.timeout(config, "query-timeout-seconds", 15));
    }

    /**
     * 从数据库加载配置数据，并存储到属性源的 source Map 中。
     */
    private void initSource() {
        this.source.putAll(loadPropertiesFromDatabase());
        log.info("Loading properties from database [{}]", source.size());
    }

    /**
     * 根据属性名称获取属性值。
     *
     * @param k 属性名称
     * @return v 属性值
     */
    @Override
    public Object getProperty(@NonNull String k) {
        return this.source.get(k);
    }

    /**
     * 从数据库加载配置数据的方法。
     *
     * @return 加载的配置数据，以 Map 的形式返回
     */
    private Map<String, Object> loadPropertiesFromDatabase() {
        Map<String, Object> properties = new HashMap<>(64);
        try {
            jdbcTemplate.query(config.getProperty("zblog.props.load-sql"), resultSet -> {
                addProperty(properties, resultSet.getString("k"), resultSet.getString("v"));
            });
            return properties;
        } catch (org.springframework.dao.DataAccessException e) {
            throw new IllegalStateException("读取启动配置失败，请检查数据库连接、超时及 zblog.props.load-sql", e);
        }
    }

    /** 重复键不依赖数据库返回顺序覆盖，错误消息只包含配置键。 */
    static void addProperty(Map<String, Object> properties, String name, String value) {
        if (StringUtils.isBlank(name)) {
            throw new IllegalStateException("数据库配置键不能为空");
        }
        String key = name.trim();
        if (properties.containsKey(key)) {
            throw new IllegalStateException("数据库配置键重复: " + key);
        }
        if ("true".equals(value) || "false".equals(value)) {
            properties.put(key, Boolean.valueOf(value));
        } else {
            properties.put(key, StringUtils.isBlank(value) ? "" : value);
        }
    }
}
