package com.github.stazxr.zblog.notification.controller;

import com.github.stazxr.zblog.notification.domain.dto.NoticeDto;
import com.github.stazxr.zblog.notification.service.NoticeService;
import com.github.stazxr.zblog.core.base.BaseConst;
import com.github.stazxr.zblog.foundation.ratelimit.annotation.RateLimit;
import com.github.stazxr.zblog.foundation.router.ApiVersion;
import com.github.stazxr.zblog.foundation.router.Router;
import com.github.stazxr.zblog.log.annotation.IgnoreLog;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 消息通知中心
 *
 * @author SunTao
 * @since 2026-12-20
 */
@RestController
@RequestMapping("/api/notices")
@Api(value = "NoticeController", tags = { "消息通知中心" })
public class NoticeController {
    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(org.springframework.http.HttpStatus.BAD_REQUEST)
    public com.github.stazxr.zblog.foundation.rest.Result<Void> invalidRequest(IllegalArgumentException ex) {
        return com.github.stazxr.zblog.foundation.rest.Result.failure("400", ex.getMessage());
    }

    @GetMapping("/inbox")
    @ApiOperation("消息通知中心")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "消息通知中心", code = "NTFCQ001")
    @IgnoreLog
    public Map<String, Object> inbox(@RequestParam("page") int page, @RequestParam("unread") boolean unread) {
        return noticeService.inbox(page, unread);
    }

    @PostMapping("/read")
    @ApiOperation("标记消息已读")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "标记消息已读", code = "NTFCU001")
    public boolean read(@Valid @RequestBody NoticeDto.Read dto) {
        return noticeService.mark(dto);
    }

    @PostMapping("/publish")
    @ApiOperation("发布后台公告")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "发布后台公告", code = "NTFCA001")
    @RateLimit(count = 6, time = 60, enableApi = false, enableIp = true)
    public long publish(@Valid @RequestBody NoticeDto dto) {
        return noticeService.publish(dto);
    }

    @GetMapping("/reports")
    @ApiOperation("消息投递记录")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "消息投递记录", code = "NTFCQ002")
    public List<Map<String, Object>> reports(@RequestParam("page") int page) {
        return noticeService.reports(page);
    }

    @GetMapping("/recipients")
    @ApiOperation("消息收件明细")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "消息收件明细", code = "NTFCQ003")
    public List<Map<String, Object>> recipients(@RequestParam("id") long id, @RequestParam("page") int page,
                                                @RequestParam("state") String state) {
        return noticeService.recipients(id, page, state);
    }

    @PostMapping("/retry")
    @ApiOperation("重试投递")
    @ApiVersion(BaseConst.ApiVersion.V_5_0_0)
    @Router(name = "重试投递", code = "NTFCU002")
    public boolean retry(@Valid @RequestBody NoticeDto.Read dto) {
        return noticeService.retry(dto.getId());
    }
}
