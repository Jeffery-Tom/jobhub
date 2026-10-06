package com.tom.xmprov2.controller;

import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.service.StatsService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/stats")
public class StatsController {

    @Resource
    private StatsService statsService;

    /** HR 数据看板 */
    @GetMapping("/hr")
    public Result hr() {
        return Result.success(statsService.hrStats());
    }

    /** 求职者数据看板 */
    @GetMapping("/seeker")
    public Result seeker() {
        return Result.success(statsService.seekerStats());
    }
}
