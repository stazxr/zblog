package com.github.stazxr.zblog.core.base;

import com.baomidou.mybatisplus.core.conditions.Wrapper;

/**
 * 基础Mapper
 *
 * @param <E> entity 实体入库
 *
 * @author SunTao
 * @since 2021-07-03
 */
public interface BaseMapper<E> extends com.baomidou.mybatisplus.core.mapper.BaseMapper<E> {
    /**
     * 禁用通用条件更新，请使用按主键更新或显式定义业务更新语句
     *
     * @param entity        实体对象 (set 条件值,可以为 null)
     * @param updateWrapper 实体对象封装操作类（可以为 null,里面的 entity 用于生成 where 语句）
     * @throws UnsupportedOperationException 调用通用条件更新时抛出
     */
    @Override
    default int update(E entity, Wrapper<E> updateWrapper) {
        throw new UnsupportedOperationException("禁止通用条件更新，请使用 updateById 或自定义更新语句");
    }
}
