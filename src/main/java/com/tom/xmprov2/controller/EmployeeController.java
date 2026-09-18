package com.tom.xmprov2.controller;

import com.github.pagehelper.PageInfo;
import com.tom.xmprov2.common.Result;
import com.tom.xmprov2.entity.Employee;
import com.tom.xmprov2.service.EmployeeService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController                    // ① 标记接口类，返回值自动转 JSON
@RequestMapping("/employee")       // ② 统一前缀，最终路径 = /employee/xxx
public class EmployeeController {

    @Resource                      // ③ 注入 Service
    private EmployeeService employeeService;

    /**
     * 新增：POST + @RequestBody（前端传 JSON）
     */
    @PostMapping("/add")
    public Result add(@RequestBody Employee employee) {
        employeeService.add(employee);
        return Result.success();   // 新增不需要返回数据
    }

    /**
     * 修改：PUT + @RequestBody
     */
    @PutMapping("/update")
    public Result update(@RequestBody Employee employee) {
        employeeService.update(employee);
        return Result.success();
    }

    /**
     * 删除单个：DELETE + @PathVariable（id 在路径里）
     */
    @DeleteMapping("/deleteById/{id}")
    public Result deleteById(@PathVariable Integer id) {
        employeeService.deleteById(id);
        return Result.success();
    }

    /**
     * 批量删除：DELETE + @RequestBody（前端传 [1,2,3]）
     */
    @DeleteMapping("/deleteBatch")
    public Result deleteBatch(@RequestBody List<Integer> ids) {
        employeeService.deleteBatch(ids);
        return Result.success();
    }

    /**
     * 查询单个：GET + @PathVariable
     */
    @GetMapping("/selectById/{id}")
    public Result selectById(@PathVariable Integer id) {
        return Result.success(employeeService.selectById(id));
    }

    /**
     * 查询全部（带条件）：GET，不加注解自动按属性名接收 ?name=张三
     */
    @GetMapping("/selectAll")
    public Result selectAll(Employee employee) {
        return Result.success(employeeService.selectAll(employee));
    }

    /**
     * 分页查询：GET + @RequestParam（带默认值）
     */
    @GetMapping("/selectPage")
    public Result selectPage(Employee employee,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<Employee> pageInfo = employeeService.selectPage(employee, pageNum, pageSize);
        return Result.success(pageInfo);
    }
}
