package com.tom.xmprov2.controller;


import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.service.ApplicationService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/application")
public class ApplicationController {

    @Resource
    private ApplicationService applicationService;


    @PostMapping("/{positionId}")          // 投递
    public Result apply(@PathVariable Integer positionId) {
        return Result.success(applicationService.apply(positionId));
    }

    @GetMapping("/my")                     // 我投的
    public Result my() {
        return Result.success(applicationService.myList());
    }

    @GetMapping("/received")               // 我收到的（HR）
    public Result received() {
        return Result.success(applicationService.receivedList());
    }

    @PutMapping("/status/{id}/{status}")   // 处理投递
    public Result updateStatus(@PathVariable Integer id, @PathVariable Integer status) {
        applicationService.updateStatus(id, status);
        return Result.success();
    }
}
