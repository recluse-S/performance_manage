package com.ruoyi.common.pojo;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

@Data
public class DeployedDay extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Integer id;

    private String user;

    private String projectName;

    private Integer userId;

    private Integer day;

    private Integer status;

    private String yearMonth;

    private Integer workId;
}
