package com.ruoyi.common.pojo;

import lombok.Data;
import org.springframework.data.annotation.Id;

import javax.persistence.Column;
import javax.persistence.Table;
import java.io.Serializable;

@Table(name = "score_adjustment")
@Data
public class ScoreAdjustment implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id")
    private Integer id;

    // 类别
    @Column(name = "category")
    private String category;

    // 归口科室
    @Column(name = "department_id")
    private String departmentId;

    // 具体描述
    @Column(name = "reason")
    private String reason;

}
