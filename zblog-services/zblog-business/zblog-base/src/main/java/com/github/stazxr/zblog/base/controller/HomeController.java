package com.github.stazxr.zblog.base.controller;

import com.github.stazxr.zblog.base.service.HomeService;
import io.swagger.annotations.Api;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 面板管理
 *
 * @author SunTao
 * @since 2026-12-22
 */
@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/home")
@Api(value = "HomeController", tags = { "面板管理" })
public class HomeController {
    private final HomeService homeService;

}
