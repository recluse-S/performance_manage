package com.ruoyi.common.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AdjustmentUpdateDTO {
    private Long code; // 明细表主键
    private String category;
    private List<String> deptNames;
    private String departmentId;
    private String level;
    private BigDecimal points;
    private String incidentPositive;
    private String incidentNegative;
    private String isAnnual;
}
