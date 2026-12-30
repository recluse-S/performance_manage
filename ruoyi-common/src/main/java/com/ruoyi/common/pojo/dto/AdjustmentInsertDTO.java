package com.ruoyi.common.pojo.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class AdjustmentInsertDTO {

    private Long id;
    private String deptName;
    private List<String> deptNames;

    // sys_user
    private String userName;

    // score_adjustment_statistics
    private Long employeeId;          // 员工ID
    private String adjustType;         // 调整类型
    private String itemCode;           // 项目编码
    private String yearQuarter;        // 年度季度
    private String evidenceUrl;
    private String reason;

    // score_adjustment_detail
    private Long code;              // 明细编码（主键）
    private Long parentId;         // 父级ID
    private BigDecimal points;         // 分值（decimal(5,1)）
    private String level;              // 级别
    private String incidentPositive;  // 定性（正向）
    private String incidentNegative;  // 定性（反向）
    private String isAnnual;           // 是否年度指标（1是/0否）

    // score_adjustment
    private String category;          // 类别
    private String departmentId;       // 部门ID
}
