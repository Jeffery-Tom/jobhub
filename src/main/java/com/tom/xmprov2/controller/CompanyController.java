package com.tom.xmprov2.controller;


import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.entity.Company;
import com.tom.xmprov2.service.CompanyService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/company")
public class CompanyController {

    @Resource
    private CompanyService companyService;

    @PostMapping                      // 创建（需登录，HR）
    public Result create(@RequestBody Company company) {
        return Result.success(companyService.create(company));
    }

    @GetMapping("/list")              // 列表（公开）
    public Result list() {
        return Result.success(companyService.list());
    }

    @GetMapping("/detail/{id}")       // 详情（公开）
    public Result detail(@PathVariable Integer id) {
        return Result.success(companyService.detail(id));
    }

    @PutMapping                       // 修改（需登录，且是自己的）
    public Result update(@RequestBody Company company) {
        companyService.update(company);
        return Result.success();
    }

    @DeleteMapping("/{id}")           // 删除（需登录，且是自己的）
    public Result delete(@PathVariable Integer id) {
        companyService.delete(id);
        return Result.success();
    }
}
