package com.ruoyi.common.pojo;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;



@Data
public class Works extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String yearMonth;

    private Integer deployedStatus;

    private Integer projectStatus;

    private Integer deptId;

    private Integer approverId;

    private String approverName;
}
