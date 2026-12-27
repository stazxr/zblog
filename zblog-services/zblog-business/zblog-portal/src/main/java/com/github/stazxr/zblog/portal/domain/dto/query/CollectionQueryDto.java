package com.github.stazxr.zblog.portal.domain.dto.query;

import com.github.stazxr.zblog.core.base.PageParam;

/** 门户公开内容分页查询。 */
public class CollectionQueryDto extends PageParam {
    private static final long serialVersionUID = 1L;

    /** 内容类型。 */
    private String section;

    /** 获取内容类型。 */
    public String getSection() {
        return section;
    }

    /** 设置内容类型。 */
    public void setSection(String section) {
        this.section = section;
    }

    /** 相册编号。 */
    private Long albumId;

    /** 获取相册编号。 */
    public Long getAlbumId() {
        return albumId;
    }

    /** 设置相册编号。 */
    public void setAlbumId(Long albumId) {
        this.albumId = albumId;
    }
}
