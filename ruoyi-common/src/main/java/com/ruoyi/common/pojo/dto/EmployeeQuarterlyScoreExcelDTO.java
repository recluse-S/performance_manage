package com.ruoyi.common.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class EmployeeQuarterlyScoreExcelDTO {
    private String deptName;
    private String leader;
    private String category;
    private String level;
    private String reason;
    private String userName;
    private String yearQuarter;
    private BigDecimal points;
    private BigDecimal score;
}
