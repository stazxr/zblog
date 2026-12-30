package com.github.stazxr.zblog.core.base;

import com.github.stazxr.zblog.foundation.exception.ServiceException;
import com.github.stazxr.zblog.foundation.exception.ThrowUtils;
import com.github.stazxr.zblog.core.util.ToStringUtils;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 分页参数
 *
 * @author SunTao
 * @since 2021-12-21
 */
@ApiModel("分页参数")
public class PageParam implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 外部分页请求的单页上限
     */
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * 默认页码
     */
    @ApiModelProperty(hidden = true)
    public static final Integer defaultPage = 1;

    /**
     * 默认每页显示的数目
     */
    @ApiModelProperty(hidden = true)
    protected static final Integer defaultPageSize = 10;

    /**
     * 页码
     */
    @ApiModelProperty("页码")
    private Integer page;

    /**
     * 每页显示的数目
     */
    @ApiModelProperty("每页显示的数目")
    private Integer pageSize;

    /**
     * 校验分页参数，页码从 1 开始，每页请求 1 至 100 条记录。
     *
     * @throws ServiceException 分页参数缺失或超出范围
     */
    public void checkPage() {
        checkPage(MAX_PAGE_SIZE);
    }

    /**
     * 校验分页参数，业务入口只能收紧全局限制。
     *
     * @param limit 业务允许的每页最大条数
     * @throws ServiceException 分页参数缺失或超出范围
     */
    public void checkPage(int limit) {
        int maximum = Math.min(limit, MAX_PAGE_SIZE);
        ThrowUtils.throwIf(page == null || pageSize == null, BaseErrorCode.ECOREA006);
        ThrowUtils.throwIf(page < 1 || pageSize < 1, BaseErrorCode.ECOREA007);
        ThrowUtils.throwIf(pageSize > maximum, BaseErrorCode.ECOREA008, maximum);
    }

    public Integer getPage() {
        return page;
    }

    public void setPage(Integer page) {
        this.page = page;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    @Override
    public String toString() {
        return ToStringUtils.buildString(this);
    }
}
