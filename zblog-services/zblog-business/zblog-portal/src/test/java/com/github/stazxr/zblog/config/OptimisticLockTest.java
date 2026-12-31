package com.github.stazxr.zblog.config;

import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.github.stazxr.zblog.dict.domain.entity.Dict;
import com.github.stazxr.zblog.permission.domain.entity.Permission;
import com.github.stazxr.zblog.role.domain.entity.Role;
import com.github.stazxr.zblog.user.domain.entity.User;
import com.github.stazxr.zblog.dict.mapper.DictMapper;
import com.github.stazxr.zblog.permission.mapper.PermissionMapper;
import com.github.stazxr.zblog.role.mapper.RoleMapper;
import com.github.stazxr.zblog.user.mapper.UserMapper;
import com.github.stazxr.zblog.role.mapper.UserRoleMapper;
import com.github.stazxr.zblog.category.domain.entity.Category;
import com.github.stazxr.zblog.tag.domain.entity.Tag;
import com.github.stazxr.zblog.site.converter.WebsiteConfigConverter;
import com.github.stazxr.zblog.site.domain.dto.WebsiteConfigDto;
import com.github.stazxr.zblog.barrage.domain.entity.BarrageMessage;
import com.github.stazxr.zblog.comment.domain.entity.Comment;
import com.github.stazxr.zblog.friendlink.domain.entity.FriendLink;
import com.github.stazxr.zblog.appearance.domain.entity.Page;
import com.github.stazxr.zblog.audit.domain.entity.SensitiveWord;
import com.github.stazxr.zblog.appearance.domain.entity.Theme;
import com.github.stazxr.zblog.appearance.domain.entity.ThemePage;
import com.github.stazxr.zblog.site.domain.entity.WebsiteLinkConfig;
import com.github.stazxr.zblog.appearance.domain.enums.ThemeOwnerType;
import com.github.stazxr.zblog.appearance.domain.enums.ThemeType;
import com.github.stazxr.zblog.barrage.mapper.BarrageMessageMapper;
import com.github.stazxr.zblog.comment.mapper.CommentMapper;
import com.github.stazxr.zblog.friendlink.mapper.FriendLinkMapper;
import com.github.stazxr.zblog.appearance.mapper.PageMapper;
import com.github.stazxr.zblog.audit.mapper.SensitiveWordMapper;
import com.github.stazxr.zblog.appearance.mapper.ThemeMapper;
import com.github.stazxr.zblog.appearance.mapper.ThemePageMapper;
import com.github.stazxr.zblog.site.mapper.WebsiteConfigMapper;
import com.github.stazxr.zblog.site.mapper.WebsiteLinkConfigMapper;
import com.github.stazxr.zblog.site.service.impl.WebsiteConfigServiceImpl;
import com.github.stazxr.zblog.article.mapper.ArticleMapper;
import com.github.stazxr.zblog.category.mapper.CategoryMapper;
import com.github.stazxr.zblog.tag.mapper.TagMapper;
import com.github.stazxr.zblog.core.audit.AuditOperatorProvider;
import com.github.stazxr.zblog.core.config.MyBatisPlusConfig;
import com.github.stazxr.zblog.core.handler.ZblogMetaObjectHandler;
import com.github.stazxr.zblog.foundation.exception.ServiceException;
import com.github.stazxr.zblog.foundation.security.core.SecurityUser;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDateTime;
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
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1;NON_KEYWORDS=USER,ROLE,COMMENT");
        jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE TABLE " + table + " (id BIGINT PRIMARY KEY, version INT NOT NULL DEFAULT 1, "
                + "update_user BIGINT, update_time TIMESTAMP(3)" + columns + ")");
        jdbc.execute("INSERT INTO " + table + " (id) VALUES (1)");
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(source);
        factory.setGlobalConfig(new GlobalConfig().setMetaObjectHandler(new ZblogMetaObjectHandler(new AuditOperatorProvider())));
        factory.setPlugins(new MyBatisPlusConfig().mybatisPlusInterceptor());
        factory.setMapperLocations(new ClassPathResource("mapper/" + type.getSimpleName() + ".xml"));
        return new SqlSessionTemplate(factory.getObject()).getMapper(type);
    }

    @AfterEach
    void close() {
        SecurityContextHolder.clearContext();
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
        assertThrows(UnsupportedOperationException.class, () -> mapper.update(null, null));
        assertThrows(UnsupportedOperationException.class, () -> mapper.update(null));
        Tag missing = new Tag();
        missing.setId(1L);
        assertThrows(UnsupportedOperationException.class, () -> missing.update(null));
        RuntimeException failure = assertThrows(RuntimeException.class, () -> mapper.updateById(missing));
        assertTrue(org.springframework.core.NestedExceptionUtils.getMostSpecificCause(failure) instanceof IllegalArgumentException);
        assertNull(jdbc.queryForObject("SELECT update_time FROM tag WHERE id = 1", java.sql.Timestamp.class));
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

    @Test
    void userRejectsStaleEdit() throws Exception {
        UserMapper mapper = mapper(UserMapper.class, "user", ", deleted INT DEFAULT 0");
        verifyEdits("user", version -> {
            User row = new User();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void roleRejectsStaleEdit() throws Exception {
        RoleMapper mapper = mapper(RoleMapper.class, "role", ", deleted INT DEFAULT 0, enabled BOOLEAN");
        verifyEdits("role", version -> {
            Role row = new Role();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void websiteLinkConfigRejectsStaleEdit() throws Exception {
        WebsiteLinkConfigMapper mapper = mapper(WebsiteLinkConfigMapper.class, "website_link_config", "");
        verifyEdits("website_link_config", version -> {
            WebsiteLinkConfig row = new WebsiteLinkConfig();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void sensitiveWordRejectsStaleEdit() throws Exception {
        SensitiveWordMapper mapper = mapper(SensitiveWordMapper.class, "sensitive_word", "");
        verifyEdits("sensitive_word", version -> {
            SensitiveWord row = new SensitiveWord();
            row.setId(1L);
            row.setVersion(version);
            return mapper.updateById(row) == 1;
        });
    }

    @Test
    void grantsAndRoleEditsShareVersion() throws Exception {
        RoleMapper mapper = mapper(RoleMapper.class, "role", ", deleted INT DEFAULT 0, enabled BOOLEAN");
        assertEquals(1, mapper.advanceVersion(1L, 1));
        assertEquals(AuditOperatorProvider.SYSTEM_USER_ID, jdbc.queryForObject("SELECT update_user FROM role WHERE id = 1", Long.class));
        assertNotNull(jdbc.queryForObject("SELECT update_time FROM role WHERE id = 1", java.sql.Timestamp.class));
        assertEquals(0, mapper.advanceVersion(1L, 1));
        Role stale = new Role();
        stale.setId(1L);
        stale.setVersion(1);
        assertEquals(0, mapper.updateById(stale));
    }

    @Test
    void membershipChangeInvalidatesUserForm() throws Exception {
        UserRoleMapper mapper = mapper(UserRoleMapper.class, "user", ", deleted INT DEFAULT 0");
        assertEquals(1, mapper.advanceUserVersions(Collections.singleton(1L)));
        assertEquals(2, jdbc.queryForObject("SELECT version FROM user WHERE id = 1", Integer.class).intValue());
    }

    @Test
    void draftEditsPreservePublicationVersion() throws Exception {
        ArticleMapper mapper = mapper(ArticleMapper.class, "article", ", lock_version INT DEFAULT 1, delete_flag INT DEFAULT 0");
        assertEquals(1, mapper.advanceLockVersion(1L, 1));
        assertEquals(0, mapper.advanceLockVersion(1L, 1));
        assertEquals(1, mapper.advanceLockVersion(1L, 2));
        assertEquals(1, jdbc.queryForObject("SELECT version FROM article WHERE id = 1", Integer.class).intValue());
        mapper.deleteArticle(1L, 1);
        assertEquals(0, mapper.advanceLockVersion(1L, 4));
    }

    @Test
    void commentAuditPreservesCountersAndRejectsStaleDelete() throws Exception {
        CommentMapper mapper = mapper(CommentMapper.class, "comment",
                ", status INT DEFAULT 0, audit_reason VARCHAR, like_count INT DEFAULT 5");
        Comment row = new Comment();
        row.setId(1L);
        row.setStatus(1);
        assertEquals(1, mapper.auditIfUnchanged(row, 0));
        assertEquals(0, mapper.auditIfUnchanged(row, 0));
        assertEquals(0, mapper.deleteComment(1L, 0));
        assertEquals(1, mapper.deleteComment(1L, 1));
        assertEquals(5, jdbc.queryForObject("SELECT like_count FROM comment", Integer.class).intValue());
    }

    @Test
    void barrageReviewOnlySucceedsOnce() throws Exception {
        BarrageMessageMapper mapper = mapper(BarrageMessageMapper.class, "barrage_message",
                ", audit_status INT DEFAULT 3, audit_reason VARCHAR, audit_user_id BIGINT, audit_time TIMESTAMP");
        BarrageMessage row = new BarrageMessage();
        row.setId(1L);
        row.setAuditStatus(1);
        assertEquals(1, mapper.auditIfUnchanged(row, 3));
        row.setAuditStatus(2);
        assertEquals(0, mapper.auditIfUnchanged(row, 3));
    }

    @Test
    void themeSwitchInvalidatesPreviousSelection() throws Exception {
        ThemeMapper mapper = mapper(ThemeMapper.class, "theme",
                ", owner_type VARCHAR DEFAULT 'SYSTEM', theme_type VARCHAR DEFAULT 'PC', is_default BOOLEAN DEFAULT TRUE");
        jdbc.execute("INSERT INTO theme (id, is_default) VALUES (2, FALSE)");
        Theme theme = new Theme();
        theme.setOwnerType(ThemeOwnerType.SYSTEM);
        theme.setThemeType(ThemeType.PC);
        assertEquals(2, mapper.lockThemeGroup(theme).size());
        mapper.inactiveSystemTheme(ThemeType.PC);
        assertEquals(1, mapper.updateSystemThemeStatus(2L, true, 1));
        assertEquals(0, mapper.updateSystemThemeStatus(1L, true, 1));
        assertEquals(2L, jdbc.queryForObject("SELECT id FROM theme WHERE is_default", Long.class).longValue());
    }

    @Test
    void auditFieldsSurviveRepeatedEditsAndConflicts() throws Exception {
        TagMapper tags = mapper(TagMapper.class, "tag", ", create_user BIGINT, create_time TIMESTAMP(3)");
        Tag tag = new Tag();
        tag.setId(2L);
        tag.setVersion(1);
        assertEquals(1, tags.insert(tag));
        assertEquals(AuditOperatorProvider.SYSTEM_USER_ID, tag.getCreateUser());
        LocalDateTime created = tag.getCreateTime();
        assertNotNull(created);
        assertNull(tag.getUpdateTime());

        SecurityUser user = new SecurityUser();
        user.setId(42L);
        user.setUsername("editor");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, Collections.emptyList()));
        tag.setCreateUser(99L);
        tag.setCreateTime(created.minusDays(1));
        tag.setUpdateUser(99L);
        tag.setUpdateTime(created.minusDays(1));
        assertEquals(1, tags.updateById(tag));
        assertEquals(42L, tag.getUpdateUser().longValue());
        assertTrue(tag.getUpdateTime().isAfter(created.minusDays(1)));
        assertEquals(created, jdbc.queryForObject("SELECT create_time FROM tag WHERE id=2", LocalDateTime.class));
        assertEquals(1L, jdbc.queryForObject("SELECT create_user FROM tag WHERE id=2", Long.class).longValue());

        SecurityContextHolder.clearContext();
        assertEquals(1, tags.updateById(tag));
        assertEquals(AuditOperatorProvider.SYSTEM_USER_ID, tag.getUpdateUser());
        tag.setVersion(1);
        assertEquals(0, tags.updateById(tag));
        assertEquals(3, jdbc.queryForObject("SELECT version FROM tag WHERE id=2", Integer.class).intValue());
    }

    @Test
    void invalidAuthenticationCannotImpersonateSystem() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("invalid", null, Collections.emptyList()));
        assertThrows(org.springframework.security.authentication.InsufficientAuthenticationException.class,
                () -> new AuditOperatorProvider().currentId());
    }
}
