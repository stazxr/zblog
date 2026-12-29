package com.github.stazxr.zblog.config;

import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.github.stazxr.zblog.base.domain.entity.Dict;
import com.github.stazxr.zblog.base.domain.entity.Permission;
import com.github.stazxr.zblog.base.mapper.DictMapper;
import com.github.stazxr.zblog.base.mapper.PermissionMapper;
import com.github.stazxr.zblog.content.domain.entity.Category;
import com.github.stazxr.zblog.content.domain.entity.Tag;
import com.github.stazxr.zblog.content.ext.domain.entity.FriendLink;
import com.github.stazxr.zblog.content.ext.domain.entity.Page;
import com.github.stazxr.zblog.content.ext.domain.entity.Theme;
import com.github.stazxr.zblog.content.ext.domain.entity.ThemePage;
import com.github.stazxr.zblog.content.ext.converter.WebsiteConfigConverter;
import com.github.stazxr.zblog.content.ext.domain.dto.WebsiteConfigDto;
import com.github.stazxr.zblog.content.ext.service.impl.WebsiteConfigServiceImpl;
import com.github.stazxr.zblog.foundation.exception.ServiceException;
import com.github.stazxr.zblog.content.ext.mapper.FriendLinkMapper;
import com.github.stazxr.zblog.content.ext.mapper.PageMapper;
import com.github.stazxr.zblog.content.ext.mapper.ThemeMapper;
import com.github.stazxr.zblog.content.ext.mapper.ThemePageMapper;
import com.github.stazxr.zblog.content.ext.mapper.WebsiteConfigMapper;
import com.github.stazxr.zblog.content.mapper.CategoryMapper;
import com.github.stazxr.zblog.content.mapper.TagMapper;
import com.github.stazxr.zblog.core.config.MyBatisPlusConfig;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Collections;
import java.util.UUID;
import java.util.function.IntPredicate;

import static org.junit.jupiter.api.Assertions.*;

/** 使用生产映射和拦截器模拟两个编辑窗口提交同一版本。 */
class OptimisticLockTest {
    private JdbcTemplate jdbc;

    /**
     * 在独立的内存数据库中创建待编辑记录并加载实际映射。
     *
     * @param type Mapper 接口
     * @param table 业务表名
     * @param columns 更新语句涉及的其他列
     * @param <T> Mapper 类型
     * @return 数据访问代理
     * @throws Exception 映射加载失败
     */
    private <T> T mapper(Class<T> type, String table, String columns) throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1;NON_KEYWORDS=USER");
        jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE TABLE " + table + " (id BIGINT PRIMARY KEY, version INT NOT NULL DEFAULT 1, "
                + "update_user BIGINT, update_time VARCHAR" + columns + ")");
        jdbc.execute("INSERT INTO " + table + " (id) VALUES (1)");
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(source);
        factory.setPlugins(new MyBatisPlusConfig().mybatisPlusInterceptor());
        factory.setMapperLocations(new ClassPathResource("mapper/" + type.getSimpleName() + ".xml"));
        return new SqlSessionTemplate(factory.getObject()).getMapper(type);
    }

    @AfterEach
    void close() {
        if (jdbc != null) {
            jdbc.execute("SHUTDOWN");
        }
    }

    /**
     * 首次提交成功，旧版本被拒绝，刷新后可以继续提交。
     *
     * @param table 业务表名
     * @param save 按指定版本提交的操作
     */
    private void verifyEdits(String table, IntPredicate save) {
        assertTrue(save.test(1));
        assertFalse(save.test(1));
        assertTrue(save.test(2));
        assertEquals(3, jdbc.queryForObject("SELECT version FROM " + table + " WHERE id = 1", Integer.class).intValue());
    }

    @Test
    void permissionRejectsStaleEdit() throws Exception {
        PermissionMapper mapper = mapper(PermissionMapper.class, "permission",
                ", pid BIGINT, perm_code VARCHAR, deleted INT DEFAULT 0");
        verifyEdits("permission", version -> {
            Permission row = new Permission();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void dictRejectsStaleEdit() throws Exception {
        DictMapper mapper = mapper(DictMapper.class, "dict", ", deleted INT DEFAULT 0");
        verifyEdits("dict", version -> {
            Dict row = new Dict();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void categoryRejectsStaleEdit() throws Exception {
        CategoryMapper mapper = mapper(CategoryMapper.class, "category", ", image_url VARCHAR");
        verifyEdits("category", version -> {
            Category row = new Category();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void tagRejectsStaleEdit() throws Exception {
        TagMapper mapper = mapper(TagMapper.class, "tag", "");
        verifyEdits("tag", version -> {
            Tag row = new Tag();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void pageRejectsStaleEdit() throws Exception {
        PageMapper mapper = mapper(PageMapper.class, "page", ", banner_height INT");
        verifyEdits("page", version -> {
            Page row = new Page();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void themeRejectsStaleEdit() throws Exception {
        ThemeMapper mapper = mapper(ThemeMapper.class, "theme",
                ", theme_name VARCHAR, theme_color VARCHAR, mask_opacity INT, description VARCHAR, preview_cover VARCHAR");
        verifyEdits("theme", version -> {
            Theme row = new Theme();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateThemeBaseInfo(row);
        });
    }

    @Test
    void themePageRejectsStaleEdit() throws Exception {
        ThemePageMapper mapper = mapper(ThemePageMapper.class, "theme_page", "");
        verifyEdits("theme_page", version -> {
            ThemePage row = new ThemePage();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void friendLinkRejectsStaleEdit() throws Exception {
        FriendLinkMapper mapper = mapper(FriendLinkMapper.class, "friend_link", "");
        verifyEdits("friend_link", version -> {
            FriendLink row = new FriendLink();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void websiteConfigRejectsStaleEdit() throws Exception {
        WebsiteConfigMapper mapper = mapper(WebsiteConfigMapper.class, "website_config",
                ", website_name VARCHAR, footer_navbar_switch BOOLEAN, friend_link_apply_switch BOOLEAN, "
                        + "https_switch BOOLEAN, comment_guest_switch BOOLEAN, barrage_message_load_size INT");
        WebsiteConfigServiceImpl service = new WebsiteConfigServiceImpl(mapper, null, null, new WebsiteConfigConverter());
        WebsiteConfigDto dto = new WebsiteConfigDto();
        dto.setId(1L);
        dto.setCommentEmojis(Collections.emptyList());
        dto.setWebsiteName("first");
        dto.setVersion(1);
        Integer next = service.editWebsiteConfig(dto);
        assertEquals(2, next.intValue());

        dto.setWebsiteName("second");
        assertEquals("ECOREA005", assertThrows(ServiceException.class, () -> service.editWebsiteConfig(dto)).getCode());
        assertEquals("first", jdbc.queryForObject("SELECT website_name FROM website_config WHERE id = 1", String.class));
        dto.setVersion(next);
        assertEquals(3, service.editWebsiteConfig(dto).intValue());
    }
}
