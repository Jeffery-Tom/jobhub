package com.tom.xmprov2.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResumeAnalysis {

    private Long id;
    private Long userId;
    private String originalFile;      // 相对 uploads/ 的路径，如 resume/xxx.pdf
    private String targetPosition;
    private String status;            // UPLOADED / ANALYZING / DONE / FAILED
    private String reportJson;        // 完整分析报告 JSON
    private Double scoreTotal;
    private Double scoreCompleteness;
    private Double scoreProfessional;
    private Double scoreMatch;
    private Double scoreLayout;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
