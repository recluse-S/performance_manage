package com.ruoyi.common.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("审核结果DTO")
public class MonthlySummaryAuditResultDTO  {
    @ApiModelProperty(value = "审核结果", required = true)
    private String result; // approve/reject

    @ApiModelProperty("驳回原因")
    private String reason;
}