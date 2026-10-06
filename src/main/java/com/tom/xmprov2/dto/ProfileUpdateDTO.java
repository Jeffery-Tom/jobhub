package com.tom.xmprov2.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class ProfileUpdateDTO {

    private String name;
    private String sex;
    private Integer age;
    private String phone;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String avatar;
    private String education;
    private String school;
    private String experience;
    private String expectSalary;
    private String introduce;
    private String resumeFile;
}
