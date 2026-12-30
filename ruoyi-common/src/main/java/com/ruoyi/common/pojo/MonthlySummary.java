package com.ruoyi.common.pojo;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class MonthlySummary  extends BaseEntity{

    private static final long serialVersionUID = 1L;

    private Long id; // 主键ID
    private Long userId; // 员工ID
    private String yearMonth; // 年月，格式为 YYYY-MM
    private String completedWork; // 开展的工作内容，存储 JSON 格式的条目
    private String status; // 状态，如 draft（进提交）、pending（审核中）、rejected（已驳回）、approved（已通过）
    private Long approverId; // 审核人ID
    private String reason;
    // 新增 items 字段，用于存储条目
    private List<SummaryItem> items;

    // SummaryItem 类，用于存储每个条目的内容和状态
    @Data
    public static class SummaryItem {
        private String content;
        private String status;
    }
}