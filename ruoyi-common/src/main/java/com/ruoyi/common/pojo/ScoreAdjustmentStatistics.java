package com.ruoyi.common.pojo;

import lombok.Data;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 考核加扣分记录实体类
 */
@Data
@Table(name = "score_adjustment_detail")
public class ScoreAdjustmentStatistics implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    // 考核人员id
    @Column(name = "employee_id")
    private Integer employeeId;

    // 审核状态
    @Enumerated(EnumType.STRING)
    @Column(name = "adjust_type")
    private String adjustType;

    // 加扣分事项编码
    @Column(name = "item_code")
    private String itemCode;

    // 具体事由
    @Column(name = "reason")
    private String reason;

    // 佐证材料路径
    @Column(name = "evidence_url")
    private String evidenceUrl;

    // 审批流程记录
    @Column(name = "approval_flow")
    private String approvalFlow;

    // 季度 YYYYQ1格式
    @Column(name = "year_quarter")
    private String yearQuarter;

    // 归口科室（没用）
    @Column(name = "department_id")
    private Integer departmentId;

    // 分值
    @Column(name = "points")
    private BigDecimal points;

    // 父级id
    private Integer parentId;

}