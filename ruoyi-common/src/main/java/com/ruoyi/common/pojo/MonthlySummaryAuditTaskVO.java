package com.ruoyi.common.pojo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel("审核任务VO")
public class MonthlySummaryAuditTaskVO {
    private Long id;
    private String userName;
    private String month;
    private String status;
    private Long assigneeId;
    private Date updateTime;
    private String rejectReason;
}