package com.ruoyi.common.pojo;

import com.ruoyi.common.annotation.Excel;
import lombok.Data;

@Data
public class PublishVO {

    @Excel(name ="姓名")
    private String name;

    @Excel(name ="主要负责同志")
    private String main;

    @Excel(name ="分管领导")
    private String charge;

    @Excel(name ="项目领导")
    private String project;

    @Excel(name ="工作质效得分")
    private Double score;
}
