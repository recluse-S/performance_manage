package com.ruoyi.common.pojo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class QuarterlyAssessment {
    /**
     * 主键ID
     */
    private Integer id;

    /**
     * 员工ID
     */
    private Integer employeeId;

    /**
     * 身份权限
     */
    private String identity;

    /**
     * 考核季度（YYYYQ1格式）
     */
    private String yearQuarter;

    /**
     * 政治表现得分
     */
    private BigDecimal politicalScore;

    private Double workScore;

    /**
     * 工作实绩得分
     */
    private Double workloadScore;

    /**
     * 加扣分项
     */
    private BigDecimal bonusPoints;

    /**
     * 工作质效得分
     */
    private BigDecimal quiltScore;

    /**
     * 民主测评得分
     */
    private BigDecimal democraticScore;

    /**
     * 自动计算总分（生成列）
     * 计算公式：politicalScore + workloadScore + qualityScore + bonusPoints + democraticScore
     */
    private BigDecimal totalScore;

    /**
     * 科室内部排名
     */
    private Integer ranking;

    /**
     * 考核等次
     */
    private String assessmentResult;


    // 其他字段
    private String userName;
    private String deptName;
    private String departmentName;
}
