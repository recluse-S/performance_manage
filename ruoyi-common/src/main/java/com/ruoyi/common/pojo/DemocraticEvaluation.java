package com.ruoyi.common.pojo;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class DemocraticEvaluation extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private Integer voterId;

    private Integer count;

    private Integer kind;

    private Integer userId;

  private Integer rnId;

  private Integer totalScore;

    private Integer kinds;

    private String nickName;

    private Integer rateeId;

    private Double score;

    private String yearQuarter;

    private LocalDateTime voteTime;
}
