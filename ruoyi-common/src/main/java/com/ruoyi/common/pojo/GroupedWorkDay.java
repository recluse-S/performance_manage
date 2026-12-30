package com.ruoyi.common.pojo;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

@Data
public class GroupedWorkDay extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private Integer projectStatus;

    private String subprojectUsers;

    private String subprojectDays;

    private String subprojectJobs;

    private String yearMonth;

}
