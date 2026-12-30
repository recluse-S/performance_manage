package com.ruoyi.common.pojo;


import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

@Data
public class WorkDay extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private Integer userId;

   private Integer approverId;

//    @Excel(name ="姓名")
   // @ExcelProperty("姓名")
    private String user;

//    @Excel(name ="项目名称",
//            wrapText = true)
   // @ExcelProperty("项目名称")
    private String projectName;

  //  @Excel(name ="时间")
   // @ExcelProperty("时间")
    private String yearMonth;

  //  @Excel(name ="赋分角色")
   // @ExcelProperty("赋分角色")
    private String job;


  //  @Excel(name ="赋分系数")
  //  @ExcelProperty("赋分系数")
    private Double rate;

   // @Excel(name ="工作天数")
//    @ExcelProperty("工作天数")
    private Integer day;

    //@Excel(name = "综合工作量")
//    @ExcelProperty("综合工作量")
    private double score;

    private String approver;

    private Integer status;

    private Integer workId;

    private String startMonth;

    private String endMonth;

//    @Excel(name ="审核人")
//    @ExcelProperty("审核人")
    private String approverName;

    // 新增分页所需字段（关键！）
    private Integer pageNum;  // 页码

    private Integer pageSize; // 每页条数

     // 新增备注字段
    private String remark;
    
    // 新增表类型字段，用于标识数据来自哪个表（work_day 或 deployed_day）
    private String tableType;

    // 得分排序方向（ascending / descending）
    private String sortOrder;

    // 是否仅查看已通过数据（普通用户 true，管理员/人事科 false）
    private Boolean excludeRejected;

}
