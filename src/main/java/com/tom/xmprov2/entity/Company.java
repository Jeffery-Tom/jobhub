package com.tom.xmprov2.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Company {

    private Integer id;
    private String name;
    private String logo;
    private String description;
    private String city;
    private String scale;        // 公司规模
    private String industry;     // 行业
    private Integer hrId;        // 创建该公司的 HR 用户 id
    private Integer views;       // 浏览量
    private LocalDateTime createTime;
}
