package com.github.stazxr.zblog.content.mapper;

import com.github.stazxr.zblog.content.domain.dto.query.ColumnQueryDto;
import com.github.stazxr.zblog.content.domain.entity.ArticleColumn;
import com.github.stazxr.zblog.content.domain.entity.Column;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/** 直接加载生产映射文件，不依赖数据库。 */
class ColumnMapperTest {
    private final Configuration configuration = new Configuration();

    private void load(Class<?> mapper) throws Exception {
        String path = "mapper/" + mapper.getSimpleName() + ".xml";
        try (InputStream stream = Resources.getResourceAsStream(path)) {
            new XMLMapperBuilder(stream, configuration, path, configuration.getSqlFragments()).parse();
        }
    }

    private BoundSql sql(Class<?> mapper, String method, Object parameter) {
        return configuration.getMappedStatement(mapper.getName() + "." + method).getBoundSql(parameter);
    }

    @Test
    void filtersAndOptimisticLock() throws Exception {
        load(ColumnMapper.class);
        ColumnQueryDto query = new ColumnQueryDto();
        query.setName("专栏");
        query.setEnabled(false);
        query.setSlug("spring-boot");
        BoundSql page = sql(ColumnMapper.class, "selectColumnList", Collections.singletonMap("query", query));
        assertTrue(page.getSql().contains("LOCATE(?, c.SLUG)"));
        assertEquals(3, page.getParameterMappings().size());
        assertTrue(page.getSql().contains("`column`"));
        Column column = new Column();
        assertEquals(1, sql(ColumnMapper.class, "existsColumnName", column).getParameterMappings().size());
        column.setId(1L);
        column.setSlug("spring-boot");
        assertEquals(2, sql(ColumnMapper.class, "existsColumnSlug", column).getParameterMappings().size());
        assertTrue(sql(ColumnMapper.class, "insertColumn", column).getSql().contains("SLUG"));
        assertEquals(2, sql(ColumnMapper.class, "existsColumnName", column).getParameterMappings().size());
        String update = sql(ColumnMapper.class, "updateColumn", column).getSql();
        assertTrue(update.contains("SLUG = ?"));
        assertTrue(update.contains("VERSION = VERSION + 1"));
        assertTrue(update.contains("WHERE ID = ? AND VERSION = ?"));
    }

    @Test
    void selectsPublishedVersionsAndBindsEveryRelation() throws Exception {
        load(ArticleColumnMapper.class);
        String detail = sql(ArticleColumnMapper.class, "selectColumnArticles",
                Collections.singletonMap("columnId", 1L)).getSql();
        assertTrue(detail.contains("COALESCE(NULLIF(r.ARTICLE_TITLE, ''), av.TITLE) AS articleTitle"));
        assertTrue(detail.contains("av.TITLE AS originalTitle"));
        BoundSql select = sql(ArticleColumnMapper.class, "selectPublishedArticles",
                Collections.singletonMap("ids", Arrays.asList(7L, 9L)));
        assertEquals(2, select.getParameterMappings().size());
        assertTrue(select.getSql().contains("av.VERSION = a.VERSION"));
        assertTrue(select.getSql().contains("av.ARTICLE_PERM != 3"));
        BoundSql insert = sql(ArticleColumnMapper.class, "insertRelations",
                Collections.singletonMap("items", Arrays.asList(new ArticleColumn(), new ArticleColumn())));
        assertEquals(10, insert.getParameterMappings().size());
        assertTrue(insert.getSql().contains("ARTICLE_TITLE"));
    }
}