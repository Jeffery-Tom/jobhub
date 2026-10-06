package com.tom.xmprov2.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private int id;
    private String username;
    private String password;
    /*
    * role: SEEKER=求职者 HR=招聘者
    * */
    private String role;
    private String name;
    private String sex;
    private int age;
    private String phone;
    private String email;
    private String avatar;
    /*
    * 以下为求职者简历信息
    * */
    private String education;
    private String school;
    private String experience;
    private String expectSalary;
    private String introduce;
    private String resumeFile;



    private LocalDateTime createTime;

}
