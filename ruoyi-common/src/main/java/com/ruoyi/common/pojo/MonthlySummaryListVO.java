package com.ruoyi.common.pojo;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class MonthlySummaryListVO {
    private Long id; // 主键ID

    private Long userId; // 员工ID
    private String yearMonth; // 年月，格式为 YYYY-MM
    private String completedWork; // 开展的工作内容
    private String status; // 状态，如 draft（草稿）、pending（审核中）、rejected（已驳回）、approved（已通过）
    private Long approverId; // 审核人ID
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间
    private String departmentName;
    private String employeeName;  //审核人
    private String reason;//驳回原因
    private  String submitter;//提交人


}
