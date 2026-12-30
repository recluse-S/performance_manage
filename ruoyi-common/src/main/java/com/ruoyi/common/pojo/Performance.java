package com.ruoyi.common.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;

import java.util.Date;
import java.util.List;


@Data
public class Performance extends BaseEntity {

    private static final long serialVersionUID = 1L;

    private Integer id;

    @Excel(name = "工作类别")
    private String kinds;

    @Excel(name = "序号", width = 8, type = Excel.Type.EXPORT)   // 仅导出，不导入
    private Integer seq;


    private Integer updateStatus;


    @Excel(name = "事项",
            wrapText = true)
    private String matters;

    @Excel(name = "目标任务及推进时间节点",
            wrapText = true)
    private String goal;


    @Excel(name = "督查月份",
            wrapText = true)
    @JsonFormat(pattern = "yyyy-MM")
    private String inspectorMonth;

    @Excel(name = "当月进展情况",
            wrapText = true)
    private String progress;

    @Excel(name = "下月推进计划",
            wrapText = true)
    private String promote;

    @Excel(name = "完成时间",
            wrapText = true,
            dateFormat = "yyyy-MM-dd")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date finishTime;

    private List<String> unitsList;

    @Excel(name = "分管领导",
            wrapText = true)
    private String leader;

    @Excel(name = "牵头科室",
            wrapText = true)
    private String department;

    @Excel(name = "参与单位",
            wrapText = true)
    private String units;

    @Excel(name = "是否办结",
            wrapText = true)
    private String status;

    @Excel(name = "亮牌结果",
            wrapText = true)
    private String result;

    @Excel(name = "具体承办人员",
            wrapText = true)
    private String undertaker;
}
