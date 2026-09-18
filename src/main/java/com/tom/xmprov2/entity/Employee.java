package com.tom.xmprov2.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Employee {
    //包装类型
    private Integer id;
    private String username;
    private String password;
    private String name;
    private String sex;
    private String no;
    private Integer age;
    private String description;
    private Integer departmentId;//对应数据库里的department_id
    private String avatar;
    private String role;

    private String departmentName;
}
