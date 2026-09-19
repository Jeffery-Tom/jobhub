package com.tom.xmprov2.mapper;

import com.tom.xmprov2.entity.Employee;
import org.apache.ibatis.annotations.Param;

import java.util.List;

//记得在启动项上加@MapperScan("com.tom.xmprov2.mapper")
public interface EmployeeMapper {

    List<Employee> selectAll(Employee employee);
    Employee selectById(Integer id);
    Employee selectByUsername(String username);
    int insert(Employee employee);
    int updateById(Employee employee);
    int deleteById(Integer id);
    int deleteBatch(@Param("ids") List<Integer> ids);
    /**
     * 统计这些部门下一共有多少名员工（批量删除前校验用）
     */
    int countByDepartmentIds(@Param("ids") List<Integer> ids);

    //加@Param注解才能和XML里的collection="ids"对上 因为
    //因为MyBatis 对单个 List 参数，默认给它起的名字叫 list，不叫 ids


}
