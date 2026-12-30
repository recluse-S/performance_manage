package com.ruoyi.common.pojo;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class Publish extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private Integer status;

    private Integer leaderId;

    private Integer projectMemberId;

    private Integer identityType;

    private Integer employeeId;

    private Double score;

    private String nickName;

    private String remark;

    private String leaderNames;

    /**
     * 政治表现得分
     */
    private BigDecimal politicalScore;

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

    private Integer count;

    private Double scores;

    private Integer userId;

    private Integer rnId;

    private Integer kinds;

    private String yearQuarter;
}
