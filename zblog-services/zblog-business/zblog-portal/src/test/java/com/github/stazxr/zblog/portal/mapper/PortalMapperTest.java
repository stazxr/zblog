package com.github.stazxr.zblog.portal.mapper;

import com.github.stazxr.zblog.portal.domain.vo.ReleaseVo;
import com.github.stazxr.zblog.portal.domain.dto.query.CollectionQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.CollectionItemVo;
import com.github.stazxr.zblog.portal.domain.entity.ArticleReaction;
import com.github.stazxr.zblog.portal.domain.dto.query.PortalArticleQueryDto;
import com.github.stazxr.zblog.portal.domain.vo.PortalArticleDetailVo;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.h2.jdbcx.JdbcDataSource;
import org.h2.tools.RunScript;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** 在独立内存库中执行门户生产映射，验证不同读者看到的文章集合。 */
class PortalMapperTest {
    /** 创建只在本次会话内存在的数据库。 */
    private SqlSession openSession() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:;MODE=MySQL;NON_KEYWORDS=USER,COMMENT");
        Configuration config = new Configuration(new Environment("test", new JdbcTransactionFactory(), source));
        config.setMapUnderscoreToCamelCase(true);
        for (String path : new String[]{"mapper/PortalMapper.xml", "mapper/ArticleReactionMapper.xml"}) {
            try (InputStream in = Resources.getResourceAsStream(path)) {
                new XMLMapperBuilder(in, config, path, config.getSqlFragments()).parse();
            }
        }
        SqlSession session = new SqlSessionFactoryBuilder().build(config).openSession();
        try (Reader reader = Resources.getResourceAsReader("portal-reading.sql")) {
            RunScript.execute(session.getConnection(), reader);
        }
        return session;
    }

    /** 验证草稿、删除、未来发布和受限文章不会混入列表或搜索结果。 */
    @Test
    void filterReadingList() throws Exception {
        try (SqlSession session = openSession()) {
            PortalArticleQueryDto query = new PortalArticleQueryDto();
            Map<String, Object> params = new HashMap<>();
            params.put("query", query);
            String statement = PortalMapper.class.getName() + ".selectArticleList";
            assertEquals(3, session.selectList(statement, params).size());
            params.put("reader", 87L);
            assertEquals(4, session.selectList(statement, params).size());
            params.put("reader", 88L);
            assertEquals(5, session.selectList(statement, params).size());
            query.setKeyword("body11");
            assertEquals(1, session.selectList(statement, params).size());
            query.setKeyword(null);
            query.setTagId(8L);
            assertEquals(1, session.selectList(statement, params).size());
        }
    }

    /** 核对同一时间发布的文章顺序、评论审核和统计口径。 */
    @Test
    void checkArticleNavigation() throws Exception {
        try (SqlSession session = openSession()) {
            PortalMapper mapper = session.getMapper(PortalMapper.class);
            assertNull(mapper.selectArticleDetail(null, 2L));
            assertNull(mapper.selectArticleDetail(87L, 3L));
            PortalArticleDetailVo article = mapper.selectArticleDetail(88L, 3L);
            assertEquals("body3", article.getContentMd());
            assertEquals("2", mapper.selectNeighbor(88L, article, true).getId());
            assertEquals("11", mapper.selectNeighbor(88L, article, false).getId());
            assertEquals(3L, mapper.selectCategories(null).get(0).getArticleCount().longValue());
            assertEquals(1, mapper.selectTags(null, null).size());
            assertEquals(3, mapper.selectPopular(null).size());
            assertEquals(1, mapper.selectLatestComments(null).size());
            assertEquals(2, mapper.selectRelated(null, 1L, 9L).size());
            assertNull(mapper.selectVisibleVersion(null, 2L, true));
            assertEquals(1, mapper.incrementViews(1L, 1));
            assertEquals(0, mapper.incrementViews(1L, 2));
        }
    }

    /** 公开列表不能包含隐藏专栏、私有内容、已删除的照片及随笔。 */
    @Test
    void filterCollections() throws Exception {
        try (SqlSession session = openSession()) {
            PortalMapper mapper = session.getMapper(PortalMapper.class);
            assertEquals(1, mapper.selectColumns(null).size());
            assertEquals(1L, mapper.selectColumns(null).get(0).getArticleCount());
            assertEquals(2L, mapper.selectColumns(88L).get(0).getArticleCount());
            CollectionQueryDto query = new CollectionQueryDto();
            Map<String, Object> params = new HashMap<>();
            params.put("query", query);
            String statement = PortalMapper.class.getName() + ".selectCollection";
            query.setSection("journal");
            assertEquals(1, session.selectList(statement, params).size());
            assertEquals(1, mapper.selectEssayImages(java.util.Arrays.asList(1L, 2L)).size());
            query.setSection("album");
            CollectionItemVo album = session.selectOne(statement, params);
            assertEquals("/api/portal/image?id=77", album.getImage());
            assertEquals(1, album.getPhotoCount());
            query.setSection("photos");
            query.setAlbumId(2L);
            assertTrue(session.selectList(statement, params).isEmpty());
            query.setAlbumId(1L);
            assertEquals(1, session.selectList(statement, params).size());
        }
    }

    /** 跨账号隔离收藏夹，检查互动统计更新和取消。 */
    @Test
    void readerReactions() throws Exception {
        try (SqlSession session = openSession()) {
            ArticleReactionMapper mapper = session.getMapper(ArticleReactionMapper.class);
            ArticleReaction item = new ArticleReaction();
            item.setArticleId(1L);
            item.setUserId(88L);
            item.setKind("save");
            assertEquals(1L, mapper.lockArticle(1L));
            assertEquals(1, mapper.insert(item));
            mapper.adjust(1L, "save", 1);
            assertTrue(mapper.state(1L, 88L).getSaved());
            assertFalse(mapper.state(1L, 99L).getSaved());
            assertEquals(1L, mapper.state(1L, 88L).getSaves());
            PortalArticleQueryDto query = new PortalArticleQueryDto();
            query.setShelf("save");
            Map<String, Object> params = new HashMap<>();
            params.put("query", query);
            String statement = PortalMapper.class.getName() + ".selectArticleList";
            assertTrue(session.selectList(statement, params).isEmpty());
            params.put("reader", 88L);
            assertEquals(1, session.selectList(statement, params).size());
            assertEquals(1, mapper.delete(item));
            mapper.adjust(1L, "save", -1);
            assertFalse(mapper.state(1L, 88L).getSaved());
            assertEquals(0L, mapper.state(1L, 88L).getSaves());
        }
    }

    /** 草稿和未来版本不可见，同秒发布按编号倒序稳定分页。 */
    @Test
    void onlyShowPublishedVersions() throws Exception {
        try (SqlSession session = openSession()) {
            java.util.List<ReleaseVo> rows = session.selectList(PortalMapper.class.getName() + ".selectReleases");
            assertEquals(2, rows.size());
            assertEquals("2.0", rows.get(0).getVersionName());
            assertEquals("first", rows.get(1).getUpdateContent());
            assertNotNull(rows.get(0).getPublishedAt());
        }
    }
}
