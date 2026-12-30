package com.ruoyi.common.pojo;


import com.ruoyi.common.annotation.Excel;
import lombok.Data;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;

import java.math.BigDecimal;

@Data
public class WorkDayExportVo {

    @Excel(name ="姓名"
            , width = 18)
    private String user;

        @Excel(name ="项目名称",
            wrapText = true)
   // @Excel("项目名称")
    private String projectName;

      @Excel(name ="时间", width = 18)
   // @ExcelProperty("时间")
    private String yearMonth;

      @Excel(name ="赋分角色", width = 18)
    //@ExcelProperty("赋分角色")
    private String job;


     @Excel(name ="赋分系数", width = 18)
    //@ExcelProperty("赋分系数")
    private Double rate;

     @Excel(name ="工作天数", width = 18)
    //@ExcelProperty("工作天数")
    private Integer day;

    @Excel(name = "综合工作量", width = 18)
    //@ExcelProperty("综合工作量")
    private Double score;

    @Excel(name ="总工作量", width = 18)
    private Double totalScore;

    @Excel(name ="审核人", width = 18)
    private String approverName;

}
