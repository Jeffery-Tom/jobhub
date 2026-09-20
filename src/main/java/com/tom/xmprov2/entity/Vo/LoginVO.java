package com.tom.xmprov2.entity.Vo;

import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private Long userId;
    private String username;
    private String role;

}
