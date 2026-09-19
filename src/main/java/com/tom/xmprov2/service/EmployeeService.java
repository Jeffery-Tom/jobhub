package com.tom.xmprov2.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tom.xmprov2.entity.Employee;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.mapper.EmployeeMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service                      //  交给 Spring 管理，Controller 才能 @Resource 注入它
public class EmployeeService {

    @Resource
    private EmployeeMapper employeeMapper;

    /**
     * 新增员工
     */
    public void add(Employee employee) {
        // ① 业务校验：账号唯一
        Employee dbEmployee = employeeMapper.selectByUsername(employee.getUsername());
        if (dbEmployee != null) {
            throw new CustomException("500", "账号已存在，请更换");
        }
        // ② 默认值处理
        if (!StringUtils.hasText(employee.getPassword())) {
            employee.setPassword("123");                 // 默认密码
        }
        if (!StringUtils.hasText(employee.getName())) {
            employee.setName(employee.getUsername());    // 没填姓名就用账号
        }
        employee.setRole("EMP");                         // 固定角色为员工
        // ③ 落库
        employeeMapper.insert(employee);
        log.info("新增员工成功，id={}", employee.getId());   // id 能拿到，靠的是 useGeneratedKeys
    }

    /**
     * 修改
     */
    public void update(Employee employee) {
        employeeMapper.updateById(employee);
    }

    /**
     * 删除单个
     */
    public void deleteById(Integer id) {
        employeeMapper.deleteById(id);
    }

    /**
     * 批量删除（一条 SQL）
     */
    public void deleteBatch(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {              // 必须判断，否则 SQL 会变成 in () 报错
            throw new CustomException("500", "请选择要删除的数据");
        }
        employeeMapper.deleteBatch(ids);
    }

    public Employee selectById(Integer id) {
        return employeeMapper.selectById(id);
    }

    public List<Employee> selectAll(Employee employee) {
        return employeeMapper.selectAll(employee);
    }

    /**
     * 分页查询
     */
    public PageInfo<Employee> selectPage(Employee employee, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);  // 开启分页
        List<Employee> list = employeeMapper.selectAll(employee);
        return PageInfo.of(list);                 // 包装成分页结果（含总数、总页数）list当前页数据
    }

    /**
     * 登录
     */
    public Employee login(String username, String password) {
        Employee db = employeeMapper.selectByUsername(username);
        if (db == null) {
            throw new CustomException("500", "该账号不存在");
        }
        if (!db.getPassword().equals(password)) {
            throw new CustomException("500", "账号或密码错误");
        }
        return db;
    }


}
