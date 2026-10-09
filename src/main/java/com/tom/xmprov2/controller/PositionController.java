package com.tom.xmprov2.controller;

import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.entity.Position;
import com.tom.xmprov2.service.PositionService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/position")
public class PositionController {

    @Resource
    private PositionService positionService;

    /** 职位列表（公开，分页+筛选） */
    @GetMapping("/list")
    public Result list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       @RequestParam(required = false) String city,
                       @RequestParam(required = false) String education,
                       @RequestParam(required = false) String keyword) {
        return Result.success(positionService.list(city, education, keyword, pageNum, pageSize));
    }

    /** 详情（公开） */
    @GetMapping("/detail/{id}")
    public Result detail(@PathVariable Integer id) {
        return Result.success(positionService.detail(id));
    }

    /** 全量上架职位（供 AI 建索引拉取，公开） */
    @GetMapping("/all")
    public Result all() {
        return Result.success(positionService.allOnline());
    }

    /** 我发布的职位（HR，含下架） */
    @GetMapping("/my")
    public Result my() {
        return Result.success(positionService.myList());
    }

    /** 发布（HR） */
    @PostMapping
    public Result create(@RequestBody Position position) {
        return Result.success(positionService.create(position));
    }

    /** 修改（HR，自己的） */
    @PutMapping
    public Result update(@RequestBody Position position) {
        positionService.update(position);
        return Result.success();
    }

    /** 上下架（HR，自己的） */
    @PutMapping("/status/{id}/{status}")
    public Result updateStatus(@PathVariable Integer id, @PathVariable Integer status) {
        positionService.updateStatus(id, status);
        return Result.success();
    }

    /** 删除（HR，自己的） */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        positionService.delete(id);
        return Result.success();
    }
}
