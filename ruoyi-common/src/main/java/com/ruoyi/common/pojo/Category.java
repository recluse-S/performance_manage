package com.ruoyi.common.pojo;

import lombok.Data;

/**
 * 工作类别实体类
 *
 * @author ruoyi
 */
@Data
public class Category {
    /** 主键ID */
    private Integer id;

    /** 类别名称 */
    private String name;

    /** 导出用序号 */
    private Integer seq;
}
