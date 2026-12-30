package com.ruoyi.common.pojo;

import lombok.Data;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Table(name = "score_adjustment_detail")
public class ScoreAdjustmentDetail implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "code")
    private Integer code;

    // 父级id
    @Column(name = "parent_id")
    private Integer parentId;

    // 分值
    @Column(name = "points")
    private BigDecimal points;

    // 级别
    @Column(name = "level")
    private String level;

    // 定性（正向）
    @Column(name = "incident_positive")
    private String incidentPositive;

    // 定性（反向）
    @Column(name = "incident_negative")
    private String incidentNegative;

    // 是否为年度指标 （1为是，0为否）
    @Column(name = "is_annual")
    private String isAnnual;
}