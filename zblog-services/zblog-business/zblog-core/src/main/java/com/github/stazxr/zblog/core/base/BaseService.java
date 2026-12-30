package com.github.stazxr.zblog.core.base;

import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 基础Service
 *
 * @param <T> 业务实体类型
 *
 * @author SunTao
 * @since 2021-07-03
 */
public interface BaseService<T extends BaseEntity> extends IService<T> {
}
