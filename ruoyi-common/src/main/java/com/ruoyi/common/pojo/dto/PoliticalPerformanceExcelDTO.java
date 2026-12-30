package com.ruoyi.common.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PoliticalPerformanceExcelDTO {
    private String deptName;
    private String leader;
    private String userName;
    private BigDecimal score;
    private String explanation;
}
