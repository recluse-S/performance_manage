package com.ruoyi.common.pojo;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

@Data
public class Total extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Integer id;

    private Integer employeeId;

    private Integer count;

    private String nickName;

    private Double workloadScore;

    private Double quiltScore;

    private Double democraticScore;

    private String yearQuarter;

    private String remarks;

    private Double workScore;
}
