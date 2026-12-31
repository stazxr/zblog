package com.github.stazxr.zblog.article.mapper;

import com.github.stazxr.zblog.column.mapper.ArticleColumnMapper;

import com.github.stazxr.zblog.column.mapper.ColumnMapper;

import com.github.stazxr.zblog.column.domain.dto.query.ColumnQueryDto;
import com.github.stazxr.zblog.column.domain.entity.ArticleColumn;
import com.github.stazxr.zblog.column.domain.entity.Column;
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
    void filtersAndDetailVersion() throws Exception {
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
        assertEquals(2, sql(ColumnMapper.class, "existsColumnName", column).getParameterMappings().size());
        BoundSql detail = sql(ColumnMapper.class, "selectColumnDetail", Collections.singletonMap("columnId", 1L));
        assertTrue(detail.getSql().contains("c.VERSION"));
    }

    @Test
    void selectsPublishedVersionsAndBindsEveryRelation() throws Exception {
        load(ArticleColumnMapper.class);
        String detail = sql(ArticleColumnMapper.class, "selectColumnArticles",
                Collections.singletonMap("columnId", 1L)).getSql();
        assertTrue(detail.contains("COALESCE(NULLIF(r.ARTICLE_TITLE, ''), av.TITLE) AS articleTitle"));
        assertTrue(detail.contains("av.TITLE AS originalTitle"));
        assertTrue(detail.contains("av.VERSION = a.VERSION"));
        BoundSql insert = sql(ArticleColumnMapper.class, "insertRelations",
                Collections.singletonMap("items", Arrays.asList(new ArticleColumn(), new ArticleColumn())));
        assertEquals(10, insert.getParameterMappings().size());
        assertTrue(insert.getSql().contains("ARTICLE_TITLE"));
    }
}