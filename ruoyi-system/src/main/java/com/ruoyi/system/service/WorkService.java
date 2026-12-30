package com.ruoyi.system.service;


import com.ruoyi.common.pojo.*;

import java.util.List;

public interface WorkService {

    int addWork(Works works);

    List<Works> getAll(Works works);

    Works month(Integer id);

   void addWorkDay(WorkDay workDay);

    void addDeployedDays(DeployedDay deployedDay);

    List<WorkDay> getWorkDay(Integer workId);

    List<DeployedDay>  getDeployedDay(Integer workId);

    List<WorkDay> getWorkDays(Integer workId);

    void deleteDeployedDay(Integer workId);

    void deleteWork(Integer[] ids);

    void deleteWorkDay(Integer workId);

    List<GroupedWorkDay> getGroupedWorkDay(WorkDay workDay) ;

    void rejectItem(Integer id);

    void approveItem(Integer id);

    List<GroupedWorkDay> getGroupedDeployedDay(WorkDay workDay);

    void reject(Integer id);

    void approve(Integer id);

    Works getWorkByYearMonth(Works works);

    Integer getDept(Integer id);

    int addWorks(Integer approverId,Integer id);

    List<Job> getJob();

    void updateJob(Job job);

 List<WorkDay> selectAuditDetail(String startMonth, String endMonth);

 List<WorkDay> allWork(WorkDay workDay);

 List<WorkDay> selectAuditDetail1(String startMonth, String endMonth,Integer userId);

    void saveRemark(WorkDay workDay);

 List<WorkDay> selectApprovedDetail(String startMonth, String endMonth);
}
