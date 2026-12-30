package com.ruoyi.common.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;
@Data
public class EmployeeQuarterlyScoreDTO {
    private Long employee_id;
    private String user_name;
    private String department_name;
    private String identity;
    private BigDecimal total_points;
}
