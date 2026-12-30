package com.ruoyi.system.mapper;

import com.ruoyi.common.pojo.*;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WorkMapper {

    int addWork(Works works);

    List<Works> getWork(Works works);

    Works month(Integer id);

    void addWorkDay(WorkDay workDay);

    void updateWork(@Param("id") Integer id, @Param("status") Integer status);

    void addDeployedDays(DeployedDay deployedDay);

    void updateDeployedDays(@Param("id") Integer id, @Param("status") Integer status);

    List<WorkDay> getWorkDay(Integer workId);

    List<DeployedDay> getDeployedDay(Integer workId);

    List<WorkDay> getWorkDays(Integer workId);

    void deleteDeployedDay(Integer workId);

    void deleteWork(Integer id);

    void deleteWorkDay(Integer workId);

    List<GroupedWorkDay> getGroupedWorkDay(WorkDay workDay);

    List<GroupedWorkDay> getGroupedDeployedDay(WorkDay workDay);

    Works getWorkByYearMonth(Works works);

    Integer getDept(Integer id);

    int addWorks(@Param("approverId") Integer approverId, @Param("id") Integer id);

    DeployedDay getWorkbyid(Integer id);

    WorkDay getWorkDayByid(Integer id);

    List<Job> getAllJob();

    void updateJob(Job job);

    /**
     * 导出：已审核的明细列表（竖向）
     */
    List<WorkDay> selectAuditDetail(@Param("startMonth") String startMonth,
                                    @Param("endMonth") String endMonth);

    List<WorkDay> selectApprovedDetail(@Param("startMonth") String startMonth,
                                       @Param("endMonth") String endMonth);

    void saveWorkDayRemark(@Param("id") Integer id, @Param("remark") String remark);
    void saveDeployedDayRemark(@Param("id") Integer id, @Param("remark") String remark);

    List<WorkDay> allWork(WorkDay workDay);


    List<WorkDay> selectAuditDetail1(@Param("startMonth") String startMonth,
                                     @Param("endMonth") String endMonth,
                                     @Param("userId") Integer userId
    );
}
