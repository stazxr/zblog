package com.github.stazxr.zblog.base.service.impl;

import com.github.stazxr.zblog.base.service.HomeService;
import com.github.stazxr.zblog.base.service.HomeContentProvider;
import com.github.stazxr.zblog.base.service.UserService;
import com.github.stazxr.zblog.base.domain.dto.query.UserQueryDto;
import java.util.Collections;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 首页面板管理服务实现层
 *
 * @author SunTao
 * @since 2022-07-19
 */
@Service
@Transactional(readOnly = true)
public class HomeServiceImpl implements HomeService {
    private final HomeContentProvider content;
    private final UserService userService;

    public HomeServiceImpl(HomeContentProvider content, UserService userService) {
        this.content = content;
        this.userService = userService;
    }

    @Override
    public Map<String, Object> myArticles() {
        return content.myArticles();
    }

    @Override
    public Map<String, Object> articleReview() {
        return Collections.singletonMap("pendingAuditCount", content.pendingArticles());
    }

    @Override
    public Map<String, Object> comments() {
        return Collections.singletonMap("total", content.comments(null));
    }

    @Override
    public Map<String, Object> pendingComments() {
        return Collections.singletonMap("total", content.comments(0));
    }

    @Override
    public Map<String, Object> visits() {
        return content.visits();
    }

    @Override
    public Map<String, Object> users() {
        UserQueryDto query = new UserQueryDto();
        query.setPage(1);
        query.setPageSize(1);
        return Collections.singletonMap("total", userService.queryUserListByPage(query).getTotal());
    }
}
