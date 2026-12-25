package com.github.stazxr.zblog.base.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 国际化消息表。 */
@TableName("i18n_message")
public class I18nMessage implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 自增主键 */
    @com.baomidou.mybatisplus.annotation.TableId(value = "id", type = com.baomidou.mybatisplus.annotation.IdType.AUTO)
    private Integer id;

    /** 消息代码，建议带前缀标识类别 */
    private String code;

    /** 语言标识，如 zh-CN、en-US */
    private String locale;

    /** 国际化文本内容 */
    private String message;

    /** 消息类型 */
    private String type;

    /** 创建时间 */
    private java.time.LocalDateTime createdAt;

    /** 更新时间 */
    private java.time.LocalDateTime updatedAt;

    /** @return 自增主键 */
    public Integer getId() {
        return id;
    }

    /** @param id 自增主键 */
    public void setId(Integer id) {
        this.id = id;
    }

    /** @return 消息代码，建议带前缀标识类别 */
    public String getCode() {
        return code;
    }

    /** @param code 消息代码，建议带前缀标识类别 */
    public void setCode(String code) {
        this.code = code;
    }

    /** @return 语言标识，如 zh-CN、en-US */
    public String getLocale() {
        return locale;
    }

    /** @param locale 语言标识，如 zh-CN、en-US */
    public void setLocale(String locale) {
        this.locale = locale;
    }

    /** @return 国际化文本内容 */
    public String getMessage() {
        return message;
    }

    /** @param message 国际化文本内容 */
    public void setMessage(String message) {
        this.message = message;
    }

    /** @return 消息类型 */
    public String getType() {
        return type;
    }

    /** @param type 消息类型 */
    public void setType(String type) {
        this.type = type;
    }

    /** @return 创建时间 */
    public java.time.LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** @param createdAt 创建时间 */
    public void setCreatedAt(java.time.LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** @return 更新时间 */
    public java.time.LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /** @param updatedAt 更新时间 */
    public void setUpdatedAt(java.time.LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
