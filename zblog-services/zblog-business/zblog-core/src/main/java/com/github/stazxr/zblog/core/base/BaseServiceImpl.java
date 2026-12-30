package com.github.stazxr.zblog.core.base;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 业务服务基础实现
 *
 * @param <M> 业务 Mapper 类型
 * @param <T> 实体类型
 *
 * @author SunTao
 * @since 2026-12-31
 */
public abstract class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements BaseService<T> {
    /**
     * 构建 Lambda 查询条件
     *
     * @return LambdaQueryWrapper
     */
    protected LambdaQueryWrapper<T> queryBuild() {
        return Wrappers.lambdaQuery();
    }

    /**
     * 判断字段值是否已存在，编辑时排除当前记录
     * 已配置 @TableLogic 的实体由 MyBatis-Plus 自动过滤已删除记录
     *
     * @param column 查重字段
     * @param value 待检查的字段值
     * @param idColumn 主键字段
     * @param id 当前记录主键，新增时为空
     * @return 字段值已存在时返回 true，字段值为空时返回 false
     */
    protected boolean existsByField(SFunction<T, ?> column, Object value, SFunction<T, ?> idColumn, Object id) {
        return existsByField(column, value, idColumn, id, null);
    }

    /**
     * 判断字段值是否已存在，支持显式过滤未配置 @TableLogic 的逻辑删除字段
     *
     * @param column 查重字段
     * @param value 待检查的字段值
     * @param idColumn 主键字段
     * @param id 当前记录主键，新增时为空
     * @param deletedColumn 布尔删除标记，为空时不追加条件，否则只查询未删除记录
     * @return 字段值已存在时返回 true，字段值为空时返回 false
     */
    protected boolean existsByField(SFunction<T, ?> column, Object value,
            SFunction<T, ?> idColumn, Object id, SFunction<T, Boolean> deletedColumn) {
        if (value == null) {
            return false;
        }

        LambdaQueryWrapper<T> query = queryBuild().eq(column, value).ne(id != null, idColumn, id);
        if (deletedColumn != null) {
            query.eq(deletedColumn, Boolean.FALSE);
        }
        return baseMapper.exists(query);
    }
}
