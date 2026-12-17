package com.github.stazxr.zblog.content.ext.mapper;

import com.github.stazxr.zblog.content.ext.converter.AlbumConverter;
import com.github.stazxr.zblog.content.ext.converter.EssayConverter;
import com.github.stazxr.zblog.content.ext.domain.dto.AlbumDto;
import com.github.stazxr.zblog.content.ext.domain.dto.EssayDto;
import com.github.stazxr.zblog.content.ext.domain.entity.AlbumPhoto;
import com.github.stazxr.zblog.content.ext.domain.entity.EssayImage;
import org.apache.ibatis.builder.xml.XMLMapperBuilder;
import org.apache.ibatis.io.Resources;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.Configuration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EssayAlbumMapperTest {
    private final Configuration configuration = new Configuration();

    @BeforeEach
    void loadMappers() throws Exception {
        for (Class<?> type : Arrays.asList(EssayMapper.class, EssayImageMapper.class, AlbumMapper.class,
                AlbumPhotoMapper.class, ContentImageMapper.class)) {
            String path = "mapper/" + type.getSimpleName() + ".xml";
            try (InputStream stream = Resources.getResourceAsStream(path)) {
                new XMLMapperBuilder(stream, configuration, path, configuration.getSqlFragments()).parse();
            }
        }
    }

    private BoundSql sql(Class<?> mapper, String method, Object... pairs) {
        Map<String, Object> params = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            params.put((String) pairs[i], pairs[i + 1]);
        }
        return configuration.getMappedStatement(mapper.getName() + "." + method).getBoundSql(params);
    }

    @Test
    void separatesPublicAndOwnerViews() {
        for (Class<?> type : Arrays.asList(EssayMapper.class, AlbumMapper.class)) {
            String method = type == EssayMapper.class ? "selectEssayList" : "selectAlbumList";
            String personal = sql(type, method, "owner", 1L).getSql();
            String portal = sql(type, method, "owner", null).getSql();
            assertTrue(personal.contains("WHERE a.CREATE_USER = ?"));
            assertTrue(portal.contains("WHERE a.VISIBILITY = 1"));
            if (type == AlbumMapper.class) {
                assertFalse(personal.contains("b.DELETED = 0"));
                assertTrue(portal.contains("b.DELETED = 0"));
            }
        }
    }

    @Test
    void checksOwnershipAndModificationTime() {
        for (String update : Arrays.asList(sql(EssayMapper.class, "updateEssay").getSql(),
                sql(AlbumMapper.class, "updateAlbum").getSql())) {
            assertTrue(update.contains("CREATE_USER = ? AND MODIFIED = ?"));
            assertTrue(update.contains("VERSION = VERSION + 1"));
        }
    }

    @Test
    void bindsAllPicturesAndRestrictsPurge() {
        assertEquals(10, sql(EssayImageMapper.class, "insertBatchItems", "items",
                Arrays.asList(new EssayImage(), new EssayImage())).getParameterMappings().size());
        assertEquals(12, sql(AlbumPhotoMapper.class, "insertBatchItems", "items",
                Arrays.asList(new AlbumPhoto(), new AlbumPhoto())).getParameterMappings().size());
        BoundSql purge = sql(AlbumPhotoMapper.class, "purgePhotos", "albumId", 5L, "ids", Arrays.asList(7L, 8L));
        assertEquals(3, purge.getParameterMappings().size());
        assertTrue(purge.getSql().contains("AND DELETED = 1"));
        String image = sql(ContentImageMapper.class, "selectImage").getSql();
        assertTrue(image.contains("p.DELETED = 0 AND a.VISIBILITY = 1"));
        assertTrue(image.contains("e.VISIBILITY = 1"));
    }

    @Test
    void convertsVisibilityWithoutExposingDrafts() {
        EssayDto essay = new EssayDto();
        essay.setVisibility("草稿");
        essay.setContent(" 内容 ");
        assertEquals(0, new EssayConverter().dtoToEntity(essay).getVisibility().intValue());
        assertEquals("内容", new EssayConverter().dtoToEntity(essay).getContent());
        AlbumDto album = new AlbumDto();
        album.setVisibility("私密");
        assertEquals(2, new AlbumConverter().dtoToEntity(album).getVisibility().intValue());
        album.setVisibility("公开");
        assertEquals(1, new AlbumConverter().dtoToEntity(album).getVisibility().intValue());
    }
}