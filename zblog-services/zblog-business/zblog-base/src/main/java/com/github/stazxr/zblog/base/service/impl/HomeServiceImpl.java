package com.github.stazxr.zblog.base.service.impl;

import com.github.stazxr.zblog.base.service.HomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 首页面板管理服务实现层
 *
 * @author SunTao
 * @since 2022-07-19
 */
@Service
@RequiredArgsConstructor
@Transactional(rollbackFor = Exception.class)
public class HomeServiceImpl implements HomeService {

}
