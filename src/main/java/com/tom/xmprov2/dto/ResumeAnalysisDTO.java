package com.tom.xmprov2.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResumeAnalysisDTO {

    @Size(max = 200, message = "目标岗位不能超过 200 字")
    private String targetPosition;
}
