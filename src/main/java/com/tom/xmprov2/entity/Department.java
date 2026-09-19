package com.tom.xmprov2.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Department {
    //一律要用包装类型的 数据库查出来的结果可能是null 用基本类型会报错
    private Integer id;
    private String name;
    private String description;

    private Integer empCount;   // 表里没有这一列，是统计出来的

}
