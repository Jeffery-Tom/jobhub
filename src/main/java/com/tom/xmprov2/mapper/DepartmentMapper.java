package com.tom.xmprov2.mapper;

import com.tom.xmprov2.entity.Department;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface DepartmentMapper {

    List<Department> selectAll(Department department);
    Department selectById(Integer id);
    Department selectByName(String name);
    int insert(Department department);
    int updateById(Department department);
    int deleteById(Integer id);
    int deleteBatch(@Param("ids") List<Integer> ids);
    int countByDepartmentIds(@Param("ids") List<Integer> ids);

}
