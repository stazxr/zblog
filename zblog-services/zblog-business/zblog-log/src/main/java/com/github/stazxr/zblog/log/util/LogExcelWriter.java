package com.github.stazxr.zblog.log.util;

import cn.hutool.poi.excel.BigExcelWriter;
import cn.hutool.poi.excel.ExcelUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.function.Function;

/** 分页读取日志，使用临时文件生成工作簿。 */
public final class LogExcelWriter {
    private LogExcelWriter() {
    }

    /**
     * 导出当前筛选结果，超出上限时在写入响应前拒绝请求。
     * @param response 下载响应
     * @param loader 分页查询
     * @param mapper 行转换函数
     * @param <T> 日志记录类型
     */
    public static <T> void write(HttpServletResponse response, Function<Page<T>, IPage<T>> loader,
                                 Function<T, Map<String, Object>> mapper) {
        IPage<T> page = loader.apply(exportPage(1));
        if (page.getTotal() > 50000) {
            throw new IllegalArgumentException("导出最多 50000 条，请缩小查询范围");
        }
        try (BigExcelWriter writer = ExcelUtil.getBigWriter()) {
            boolean header = true;
            long pages = page.getPages();
            for (int index = 1; index <= pages; index++) {
                if (index > 1) {
                    page = loader.apply(exportPage(index));
                }
                for (T record : page.getRecords()) {
                    writer.writeRow(mapper.apply(record), header);
                    header = false;
                }
            }
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=logs.xlsx");
            writer.flush(response.getOutputStream(), false);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    /**
     * 创建内部导出批次，仅首批查询总数。
     *
     * @param index 批次页码
     * @param <T> 导出记录类型
     * @return 导出分页参数
     */
    private static <T> Page<T> exportPage(long index) {
        Page<T> page = new Page<>(index, 1000, index == 1);
        page.setMaxLimit(1000L);
        return page;
    }
}
