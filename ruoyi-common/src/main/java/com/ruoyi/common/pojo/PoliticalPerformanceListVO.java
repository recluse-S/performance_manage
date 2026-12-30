package com.ruoyi.common.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
public class PoliticalPerformanceListVO {
    private Long id;
//员工id
    private Long userId;
//打分人id
    private Long assessId;
//得分说明
    private String explanation;
//得分
    private String core;
//YYYYQ1格式
    private String yearQuarter;
//打分时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date voteTime;
//被打分人姓名
    private String assessedName;
    //打分人姓名
    private String assessorName;

}
