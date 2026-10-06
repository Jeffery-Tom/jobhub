package com.tom.xmprov2.entity.Vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserVO {

    private int id;
    private String username;
    private String role;
    private String name;
    private String sex;
    private int age;
    private String phone;
    private String email;
    private String avatar;
    private String education;
    private String school;
    private String experience;
    private String expectSalary;
    private String introduce;
    private String resumeFile;
    private LocalDateTime createTime;
}
