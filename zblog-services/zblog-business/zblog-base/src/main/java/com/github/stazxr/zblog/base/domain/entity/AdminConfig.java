package com.github.stazxr.zblog.base.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/** 后台配置预留表，当前版本仅定义编号。 */
@TableName("admin_config")
public class AdminConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 配置编号。 */
    private Long id;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }
}
