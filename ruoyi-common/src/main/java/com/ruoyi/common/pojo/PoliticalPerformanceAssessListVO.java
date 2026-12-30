package com.ruoyi.common.pojo;

import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.annotation.Excels;
import com.ruoyi.common.core.domain.BaseEntity;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysRole;
import lombok.Data;

import java.util.Date;
import java.util.List;
@Data
public class PoliticalPerformanceAssessListVO extends BaseEntity {
    /** 记录ID */
    private Long id;

    /** 用户ID */
    @Excel(name = "用户序号", type = Excel.Type.EXPORT, cellType = Excel.ColumnType.NUMERIC, prompt = "用户编号")
    private Long userId;

    /** 部门ID */
    @Excel(name = "部门编号", type = Excel.Type.IMPORT)
    private Long deptId;

    /** 用户账号 */
    @Excel(name = "登录名称")
    private String userName;

    /** 用户昵称 */
    @Excel(name = "用户名称")
    private String nickName;

    /** 用户邮箱 */
    @Excel(name = "用户邮箱")
    private String email;

    /** 手机号码 */
    @Excel(name = "手机号码", cellType = Excel.ColumnType.TEXT)
    private String phonenumber;

    /** 用户性别 */
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    private String sex;

    /** 账号状态（0正常 1停用） */
    private String status;

    @Excel(name = "得分说明")
    private String explanation;

@Excel(name = "得分")
private String core;
    /** 删除标志（0代表存在 2代表删除） */
    private String delFlag;
private String yearQuarter;
    @Excel(name = "状态")

private String quarterStatus;
    @Excel(name = "部门名称")

private String deptName;
    @Excel(name = "评分时间")

    private String voteTime;

    private Long assessId;
    @Excel(name = "评分人")

    private String assessName;
//    /** 最后登录IP */
//    @Excel(name = "最后登录IP", type = Excel.Type.EXPORT)
//    private String loginIp;
//
//    /** 最后登录时间 */
//    @Excel(name = "最后登录时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss", type = Type.EXPORT)
//    private Date loginDate;

    /** 部门对象 */


    /** 角色对象 */
    private List<SysRole> roles;

    /** 角色组 */
    private Long[] roleIds;

    /** 岗位组 */
    private Long[] postIds;

    /** 角色ID */
    private Long roleId;

}
