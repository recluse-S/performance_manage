package com.ruoyi.common.pojo;

import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysRole;
import lombok.Data;

import java.util.List;

@Data
public class PoliticalDTO {
    private Long userId;

    /** 部门ID */
    private Long deptId;

    /** 用户账号 */
    private String userName;


    private String nickName;


    private String email;

    private String phonenumber;


    private String sex;



    private String status;

    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;

    private String selectedQuarter;
    private String currentQuarter;
    private String deptName;
private String pageSize;
private String pageNum;
    private SysDept dept;

    /** 角色对象 */
    private List<SysRole> roles;

    /** 角色组 */
    private Long[] roleIds;

    /** 岗位组 */
    private Long[] postIds;

    /** 角色ID */
    private Long roleId;
}
