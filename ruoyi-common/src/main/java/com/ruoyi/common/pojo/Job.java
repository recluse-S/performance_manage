package com.ruoyi.common.pojo;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

@Data
public class Job extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Integer id;

    private String name;

    private Double rate;
}
