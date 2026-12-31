package com.github.stazxr.zblog.article.service;

import com.github.stazxr.zblog.column.service.ColumnService;

import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import com.github.stazxr.zblog.column.converter.ColumnConverter;
import com.github.stazxr.zblog.column.domain.dto.ArticleColumnDto;
import com.github.stazxr.zblog.column.domain.dto.ColumnDto;
import com.github.stazxr.zblog.column.mapper.ArticleColumnMapper;
import com.github.stazxr.zblog.article.mapper.ArticleMapper;
import com.github.stazxr.zblog.column.mapper.ColumnMapper;
import com.github.stazxr.zblog.column.service.impl.ColumnServiceImpl;
import com.github.stazxr.zblog.core.config.MyBatisPlusConfig;
import com.github.stazxr.zblog.foundation.exception.ServiceException;
import com.github.stazxr.zblog.foundation.sequence.core.id.IdGenerator;
import com.github.stazxr.zblog.foundation.sequence.util.SequenceUtils;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.AnnotationTransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


/** 使用实际映射和事务代理验证专栏保存，独立于业务数据库。 */
class ColumnServiceTest {
    private ColumnService service;
    private JdbcTemplate jdbc;
    private ArticleMapper articles;

    @BeforeEach
    void setup() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;NON_KEYWORDS=USER;DB_CLOSE_DELAY=-1");
        jdbc = new JdbcTemplate(source);
        jdbc.execute("CREATE TABLE `column` (id BIGINT PRIMARY KEY, name VARCHAR(60), slug VARCHAR(100), "
                + "description VARCHAR(1000), enabled BOOLEAN, sort INT, version INT NOT NULL DEFAULT 1, "
                + "create_user BIGINT, create_time VARCHAR, update_user BIGINT, update_time VARCHAR)");
        jdbc.execute("CREATE TABLE user (id BIGINT, username VARCHAR)");
        jdbc.execute("CREATE TABLE article (id BIGINT, delete_flag INT, version INT, article_status INT)");
        jdbc.execute("CREATE TABLE article_version (article_id BIGINT, version INT, title VARCHAR, article_perm INT, publish_time TIMESTAMP)");
        jdbc.execute("CREATE TABLE article_column_relation (id BIGINT, column_id BIGINT, article_id BIGINT, "
                + "article_title VARCHAR, sort INT)");
        jdbc.execute("INSERT INTO `column` (id,name,slug,enabled,sort) VALUES (1,'old','old',false,1)");
        jdbc.execute("INSERT INTO article_column_relation (column_id,article_id) VALUES (1,42)");

        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(source);
        factory.setPlugins(new MyBatisPlusConfig().mybatisPlusInterceptor());
        factory.setMapperLocations(new ClassPathResource("mapper/ColumnMapper.xml"),
                new ClassPathResource("mapper/ArticleColumnMapper.xml"), new ClassPathResource("mapper/ArticleMapper.xml"));
        SqlSessionTemplate session = new SqlSessionTemplate(factory.getObject());
        articles = session.getMapper(ArticleMapper.class);
        ColumnServiceImpl target = new ColumnServiceImpl(session.getMapper(ArticleColumnMapper.class),
                articles::selectColumnCandidateIds, new ColumnConverter());
        ReflectionTestUtils.setField(target, "baseMapper", session.getMapper(ColumnMapper.class));
        ProxyFactory proxy = new ProxyFactory(target);
        TransactionInterceptor interceptor = new TransactionInterceptor();
        interceptor.setTransactionManager(new DataSourceTransactionManager(source));
        interceptor.setTransactionAttributeSource(new AnnotationTransactionAttributeSource());
        proxy.addAdvice(interceptor);
        service = (ColumnService) proxy.getProxy();
    }

    @AfterEach
    void closeDatabase() {
        jdbc.execute("SHUTDOWN");
    }

    private ColumnDto draft() {
        ColumnDto dto = new ColumnDto();
        dto.setName("new");
        dto.setSlug("new");
        dto.setSort(1);
        dto.setEnabled(false);
        dto.setArticleList(Collections.emptyList());
        return dto;
    }

    @Test
    void onlyCurrentPublishedVersionsCanBeSelected() {
        jdbc.execute("INSERT INTO article VALUES (1,0,2,5),(2,0,1,5),(3,1,1,5),(4,0,1,2),(5,0,1,5),(6,0,1,5),(7,0,1,5)");
        jdbc.execute("INSERT INTO article_version VALUES (1,1,'old',1,NOW()),(1,2,'private',3,NOW()),"
                + "(2,1,'public',1,NOW()),(3,1,'deleted',1,NOW()),(4,1,'draft',1,NOW()),"
                + "(5,1,'future',1,DATEADD('DAY',1,NOW())),(6,1,'members',2,NOW())");
        Set<Long> ids = new HashSet<>(Arrays.asList(1L, 2L, 3L, 4L, 5L, 6L, 7L));
        assertEquals(new HashSet<>(Arrays.asList(2L, 6L)),
                new HashSet<>(articles.selectColumnCandidateIds(ids)));

        ColumnDto dto = draft();
        dto.setId(1L);
        dto.setVersion(1);
        dto.setEnabled(true);
        ArticleColumnDto first = new ArticleColumnDto();
        first.setArticleId(6L);
        first.setArticleTitle("members");
        ArticleColumnDto second = new ArticleColumnDto();
        second.setArticleId(1L);
        second.setArticleTitle("intro");
        dto.setArticleList(Arrays.asList(first, second));
        assertEquals("ECOLUA003", assertThrows(ServiceException.class, () -> service.editColumn(dto)).getCode());
        second.setArticleId(6L);
        assertEquals("ECOLUA005", assertThrows(ServiceException.class, () -> service.editColumn(dto)).getCode());
        second.setArticleId(2L);
        Object previous = ReflectionTestUtils.getField(SequenceUtils.class, "idGenerator");
        AtomicLong sequence = new AtomicLong();
        try {
            ReflectionTestUtils.setField(SequenceUtils.class, "idGenerator", (IdGenerator) () -> Long.toString(sequence.incrementAndGet()));
            service.editColumn(dto);
        } finally {
            ReflectionTestUtils.setField(SequenceUtils.class, "idGenerator", previous);
        }
        assertEquals(Arrays.asList(6L, 2L),
                jdbc.queryForList("SELECT article_id FROM article_column_relation ORDER BY sort", Long.class));
    }

    @Test
    void createsDraftAndRejectsDuplicateName() {
        service.addColumn(draft());
        assertEquals(1, jdbc.queryForObject("SELECT version FROM `column` WHERE slug='new'", Integer.class));
        assertEquals("ECOLUA000", assertThrows(ServiceException.class, () -> service.addColumn(draft())).getCode());
    }

    @Test
    void staleEditorCannotOverwriteColumnOrDirectory() {
        ColumnDto dto = draft();
        dto.setId(1L);
        dto.setVersion(service.queryColumnDetail(1L).getVersion());
        assertEquals(1, dto.getVersion());
        service.editColumn(dto);
        assertEquals(2, service.queryColumnDetail(1L).getVersion());
        assertEquals(2, jdbc.queryForObject("SELECT version FROM `column` WHERE id=1", Integer.class));
        assertEquals(0, jdbc.queryForObject("SELECT COUNT(*) FROM article_column_relation", Integer.class));
        jdbc.execute("INSERT INTO article_column_relation (column_id,article_id) VALUES (1,99)");
        dto.setName("stale");
        assertEquals("ECOLUA007", assertThrows(ServiceException.class, () -> service.editColumn(dto)).getCode());
        assertEquals("new", jdbc.queryForObject("SELECT name FROM `column` WHERE id=1", String.class));
        assertEquals(99, jdbc.queryForObject("SELECT article_id FROM article_column_relation", Integer.class));
    }

    @Test
    void cannotEditWithoutVersion() {
        ColumnDto dto = draft();
        dto.setId(1L);
        assertEquals("ECOLUA007", assertThrows(ServiceException.class, () -> service.editColumn(dto)).getCode());
        assertEquals(1, service.queryColumnDetail(1L).getVersion());
    }

    @Test
    void invalidArticleRollsBackVersionAndDirectory() {
        ColumnDto dto = draft();
        dto.setId(1L);
        dto.setVersion(1);
        dto.setArticleList(Collections.singletonList(new ArticleColumnDto()));
        assertEquals("ECOLUA003", assertThrows(ServiceException.class, () -> service.editColumn(dto)).getCode());
        assertEquals(1, jdbc.queryForObject("SELECT version FROM `column` WHERE id=1", Integer.class));
        assertEquals(42, jdbc.queryForObject("SELECT article_id FROM article_column_relation", Integer.class));
    }

    @Test
    void rejectsMissingListNullItemAndEmptyEnabledColumn() {
        ColumnDto dto = draft();
        dto.setArticleList(null);
        assertEquals("ECOLUA002", assertThrows(ServiceException.class, () -> service.addColumn(dto)).getCode());
        dto.setArticleList(Collections.singletonList(null));
        assertEquals("ECOLUA003", assertThrows(ServiceException.class, () -> service.addColumn(dto)).getCode());
        dto.setEnabled(true);
        dto.setArticleList(Collections.emptyList());
        assertEquals("ECOLUA002", assertThrows(ServiceException.class, () -> service.addColumn(dto)).getCode());
    }
}
