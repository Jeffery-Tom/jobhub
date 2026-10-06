package com.tom.xmprov2.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Application {

    private Integer id;
    private Integer userId;        // 求职者 id
    private Integer positionId;
    private Integer hrId;          // 冗余字段：方便 HR 查"我收到的投递"
    private Integer status;        // 0待处理 1已查看 2邀约面试 3不合适
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    /*
    * 以下字段在数据库里没有,是联表查出来的
    * 前端展示投递记录的时候需要:职位名 + 公司名 + 求职者名
    * */
    private String positionTitle;  // 职位名称（join position）
    private String companyName;    // 公司名（join position → company）
    private String userName;       // 求职者姓名（join user）
    private String resumeSummary;  // 求职者简历摘要（join user.introduce）
}
