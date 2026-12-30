package com.ruoyi.common.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

@Data
public class PoliticalPerformance extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long id;

    private Long userId;

    private Long assessId;

    private String explanation;

    private String core;

    private String yearQuarter;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date voteTime;
}