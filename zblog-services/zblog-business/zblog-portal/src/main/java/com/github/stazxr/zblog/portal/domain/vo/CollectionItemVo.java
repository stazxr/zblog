package com.github.stazxr.zblog.portal.domain.vo;

/** 公开随笔、相册及照片展示信息。 */
public class CollectionItemVo {

    /** 内容编号。 */
    private Long id;

    /** 获取内容编号。 */
    public Long getId() {
        return id;
    }

    /** 设置内容编号。 */
    public void setId(Long id) {
        this.id = id;
    }

    /** 标题或心情。 */
    private String title;

    /** 获取标题或心情。 */
    public String getTitle() {
        return title;
    }

    /** 设置标题或心情。 */
    public void setTitle(String title) {
        this.title = title;
    }

    /** 说明或正文。 */
    private String description;

    /** 获取说明或正文。 */
    public String getDescription() {
        return description;
    }

    /** 设置说明或正文。 */
    public void setDescription(String description) {
        this.description = description;
    }

    /** 创建时间。 */
    private String created;

    /** 获取创建时间。 */
    public String getCreated() {
        return created;
    }

    /** 设置创建时间。 */
    public void setCreated(String created) {
        this.created = created;
    }

    /** 发布地点。 */
    private String location;

    /** 获取发布地点。 */
    public String getLocation() {
        return location;
    }

    /** 设置发布地点。 */
    public void setLocation(String location) {
        this.location = location;
    }

    /** 封面地址。 */
    private String image;

    /** 获取封面地址。 */
    public String getImage() {
        return image;
    }

    /** 设置封面地址。 */
    public void setImage(String image) {
        this.image = image;
    }

    /** 照片数。 */
    private Integer photoCount;

    /** 获取照片数。 */
    public Integer getPhotoCount() {
        return photoCount;
    }

    /** 设置照片数。 */
    public void setPhotoCount(Integer photoCount) {
        this.photoCount = photoCount;
    }

    /** 随笔配图。 */
    private java.util.List<String> images;

    /** 获取随笔配图。 */
    public java.util.List<String> getImages() {
        return images;
    }

    /** 设置随笔配图。 */
    public void setImages(java.util.List<String> images) {
        this.images = images;
    }
}
