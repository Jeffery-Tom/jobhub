package com.tom.xmprov2.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Position {

    private Integer id;
    private String title;          // 职位名称
    private Integer companyId;
    private Integer hrId;          // 发布人
    private String salary;
    private String city;
    private String experience;
    private String education;
    private String description;
    private Integer status;        // 1上架 0下架
    private Integer views;
    private Integer applyCount;    // 投递数
    private LocalDateTime createTime;

    /**
     *  数据库 position 表里【没有】这一列
     * 它是联表查出来的：left join company → company.name as companyName
     * 职位列表页要显示"公司名"，所以必须加这个属性，否则值会被丢掉
     */
    private String companyName;
}
