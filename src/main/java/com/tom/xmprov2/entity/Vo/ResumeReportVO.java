package com.tom.xmprov2.entity.Vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 简历分析报告出参。
 * 不含 userId / originalFile（本地磁盘路径不外泄），
 * report 已从 DB 的 JSON 字符串解析为对象返回给前端。
 */
@Data
public class ResumeReportVO {

    private Long id;
    private String targetPosition;
    private String status;
    private Double scoreTotal;
    private Double scoreCompleteness;
    private Double scoreProfessional;
    private Double scoreMatch;
    private Double scoreLayout;
    private Object report;            // 列表接口不填充
    private LocalDateTime createdAt;
}
