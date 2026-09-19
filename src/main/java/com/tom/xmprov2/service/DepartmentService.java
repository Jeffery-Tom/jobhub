package com.tom.xmprov2.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.tom.xmprov2.entity.Department;
import com.tom.xmprov2.entity.Employee;
import com.tom.xmprov2.exception.CustomException;
import com.tom.xmprov2.mapper.DepartmentMapper;
import com.tom.xmprov2.mapper.EmployeeMapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
public class DepartmentService {
    @Resource
    private DepartmentMapper departmentMapper;
    @Resource
    private EmployeeMapper employeeMapper;   // 删除部门前要查员工，所以要注入它

//    新增部门
    public void add(Department department) {
        //1名称不能为空
        if(!StringUtils.hasText(department.getName())) {
            throw new CustomException("500","名称不能为空");
        }
        //2.名称必须唯一,唯一校验
        Department db = departmentMapper.selectByName(department.getName());
        if(db != null){
            throw new CustomException("500","该部门已存在");
        }
        //3.落库
        departmentMapper.insert(department);
        log.info("新增部门成功,id={}",department.getId());
    }

    //修改部门
    public void update(Department department){
        //必须传id修改,没有id就是全表更新
        if(department.getId() == null){
            throw new CustomException("500","缺少id,无法修改!");
        }
        //名称唯一校验(必须排除自己)
        Department db = departmentMapper.selectByName(department.getName());
                                     //注意db.getId()有可能为null 如果在前面可能会空指针
        if(db != null && !department.getId().equals(db.getId())){
            throw new CustomException("500","部门已存在");
        }
        departmentMapper.updateById(department);
    }

    /**
     * 删除单个部门：先检查下面有没有员工
     */
    public void deleteById(Integer id) {
        Employee query = new Employee();
        query.setDepartmentId(id);                     // 用对象装条件，复用 selectAll 的动态 SQL
        List<Employee> list = employeeMapper.selectAll(query);
        if (!list.isEmpty()) {
            throw new CustomException("500", "该部门下还有员工，不能删除");
        }
        departmentMapper.deleteById(id);
    }

    /**
     * 批量删除：一条 SQL 查出这些部门下的员工总数，不循环
     */
    public void deleteBatch(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new CustomException("500", "请选择要删除的数据");
        }
        int count = employeeMapper.countByDepartmentIds(ids);
        if (count > 0) {
            throw new CustomException("500", "所选部门中还有 " + count + " 名员工，不能删除");
        }
        departmentMapper.deleteBatch(ids);
    }

    public Department selectById(Integer id) {
        return departmentMapper.selectById(id);
    }

    public List<Department> selectAll(Department department) {
        return departmentMapper.selectAll(department);
    }

    /**
     * 分页查询
     */
    public PageInfo<Department> selectPage(Department department, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);     //  必须紧跟下面第一个查询
        List<Department> list = departmentMapper.selectAll(department);
        return PageInfo.of(list);
    }
}
