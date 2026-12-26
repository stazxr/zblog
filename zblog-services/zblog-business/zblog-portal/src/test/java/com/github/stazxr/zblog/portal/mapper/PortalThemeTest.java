package com.github.stazxr.zblog.portal.mapper;

import com.github.stazxr.zblog.content.ext.domain.enums.ThemeType;
import com.github.stazxr.zblog.content.ext.domain.vo.ThemePageVo;
import com.github.stazxr.zblog.content.ext.mapper.ThemeMapper;
import com.github.stazxr.zblog.content.ext.mapper.ThemePageMapper;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** 在独立内存库中执行门户生产映射，验证主题归属及无封面页面。 */
class PortalThemeTest {
    /** 创建只在本次会话内存在的数据库。 */
    private SqlSession openSession() throws Exception {
        JdbcDataSource source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:;MODE=MySQL;NON_KEYWORDS=USER,COMMENT");
        Configuration config = new Configuration(new Environment("test", new JdbcTransactionFactory(), source));
        config.setMapUnderscoreToCamelCase(true);
        for (String path : new String[]{"mapper/ThemeMapper.xml", "mapper/ThemePageMapper.xml"}) {
            try (InputStream in = Resources.getResourceAsStream(path)) {
                new XMLMapperBuilder(in, config, path, config.getSqlFragments()).parse();
            }
        }
        SqlSession session = new SqlSessionFactoryBuilder().build(config).openSession();
        try (Reader reader = Resources.getResourceAsReader("portal-theme.sql")) {
            RunScript.execute(session.getConnection(), reader);
        }
        return session;
    }

    /** 已激活主题只匹配同一用户、同一终端，系统默认独立查询。 */
    @Test
    void selectThemeByOwnerAndDevice() throws Exception {
        try (SqlSession session = openSession()) {
            ThemeMapper mapper = session.getMapper(ThemeMapper.class);
            assertEquals(2L, mapper.selectUserCurrentTheme(7L, ThemeType.PC).getId());
            assertNull(mapper.selectUserCurrentTheme(8L, ThemeType.PC));
            assertNull(mapper.selectUserCurrentTheme(7L, ThemeType.MOBILE));
            assertEquals(1L, mapper.selectDefaultTheme(ThemeType.PC).getId());
            assertEquals(3L, mapper.selectDefaultTheme(ThemeType.MOBILE).getId());
        }
    }

    /** 同页多张候选图不混入其他主题，无图时仍返回页面规则。 */
    @Test
    void preservePageRules() throws Exception {
        try (SqlSession session = openSession()) {
            ThemePageMapper mapper = session.getMapper(ThemePageMapper.class);
            List<ThemePageVo> rows = mapper.selectPortalPages(2L);
            assertEquals(3, rows.size());
            assertEquals("a.jpg", rows.get(0).getPageCover());
            assertEquals("b.jpg", rows.get(1).getPageCover());
            assertEquals("NONE", rows.get(2).getDisplayMode());
            assertEquals("#012345", rows.get(2).getThemeColor());
            assertEquals(0, rows.get(0).getMaskOpacity());
            assertEquals(260, rows.get(0).getBannerHeight());
            assertEquals(2, mapper.selectPortalPages(null).size());
            assertNull(mapper.selectPortalPages(null).get(0).getPageCover());
        }
    }
}
