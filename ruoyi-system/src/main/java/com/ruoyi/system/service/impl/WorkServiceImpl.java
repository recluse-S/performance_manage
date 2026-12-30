package com.ruoyi.system.service.impl;

import com.ruoyi.common.pojo.*;
import com.ruoyi.system.mapper.TotalMapper;
import com.ruoyi.system.mapper.WorkMapper;
import com.ruoyi.system.service.WorkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

@Service
public class WorkServiceImpl implements WorkService {
    @Autowired
    private WorkMapper workMapper;
    @Autowired
    private TotalMapper totalMapper;

    @Override
    public int addWork(Works works) {
    int row  =  workMapper.addWork(works);
        return row;
    }

    @Override
    public List<Works> getAll(Works works) {
        return workMapper.getWork(works);
    }

    @Override
    public Works month(Integer id) {
        return workMapper.month(id);
    }

    @Override
    public void addWorkDay(WorkDay workDay) {
        workMapper.addWorkDay(workDay);
    }

    @Override
    public void addDeployedDays(DeployedDay deployedDay) {
        workMapper.addDeployedDays(deployedDay);
    }

    @Override
    public List<WorkDay> getWorkDay(Integer workId) {
        return workMapper.getWorkDay(workId);
    }

    @Override
    public List<DeployedDay> getDeployedDay(Integer workId) {
        return workMapper.getDeployedDay(workId);
    }

    @Override
    public List<WorkDay> getWorkDays(Integer workId) {
        return workMapper.getWorkDays(workId);
    }

    @Override
    public void deleteDeployedDay(Integer workId) {
        workMapper.deleteDeployedDay(workId);
    }

    @Override
    public void deleteWork(Integer[] ids) {
        for (Integer id : ids)
        {
            workMapper.deleteWork(id);
        }
    }

    @Override
    public void deleteWorkDay(Integer workId) {
        workMapper.deleteWorkDay(workId);
    }

    @Override
    public List<GroupedWorkDay> getGroupedWorkDay(WorkDay workDay) {
        return  workMapper.getGroupedWorkDay(workDay);
    }
    @Override
    public List<GroupedWorkDay> getGroupedDeployedDay(WorkDay workDay) {
        return workMapper.getGroupedDeployedDay(workDay);
    }

    @Override
    public void reject(Integer id) {
        DeployedDay workbyid = workMapper.getWorkbyid(id);
        int status =3;
        workMapper.updateDeployedDays(id,status);
        DeployedDay workbyid1 = workMapper.getWorkbyid(id);
        String yearMonthStr = workbyid.getYearMonth(); // 假设返回的是"2025-02"
        String year = convertToYear(yearMonthStr);
        String quarter = convertToQuarter(yearMonthStr);
        Total total = totalMapper.selectById(workbyid.getUserId(),quarter);
        Total total2 = totalMapper.selectById(workbyid.getUserId(), year);
        List<Job> allJob = workMapper.getAllJob();
        double rate = 0.0;
// 查找匹配的 job 并获取 rate
        for (Job job : allJob) {
            // 如果名字是“抽调人员”或者 id 是 6，则使用对应的 rate
            if ("抽调人员".equals(job.getName()) ) {
                rate = job.getRate();
                break;
            }
        }
        if (total != null  && workbyid.getStatus() != 1) {
            Double A = total.getWorkScore();
            total.setWorkScore( A - workbyid1.getDay()*rate );
            totalMapper.updateTotal(total);
        }
        if (total2  != null && workbyid.getStatus() != 1){
            Double A1 = total2.getWorkScore();
            Double B1=A1-workbyid1.getDay()*rate;
            total2.setWorkScore(B1);
            totalMapper.updateTotal(total2);
        }
    }

    @Override
    public void approve(Integer id) {
        int projectStatus =2;
        workMapper.updateDeployedDays(id,projectStatus);
        DeployedDay workbyid = workMapper.getWorkbyid(id);
        String yearMonthStr = workbyid.getYearMonth(); // 假设返回的是"2025-02"
        String year = convertToYear(yearMonthStr);
        String quarter = convertToQuarter(yearMonthStr);
        Total total = totalMapper.selectById(workbyid.getUserId(),quarter);
        Total total2 = totalMapper.selectById(workbyid.getUserId(), year);
        List<Job> allJob = workMapper.getAllJob();
        double rate = 0.0;
// 查找匹配的 job 并获取 rate
        for (Job job : allJob) {
            // 如果名字是“抽调人员”或者 id 是 6，则使用对应的 rate
            if ("抽调人员".equals(job.getName()) ) {
                rate = job.getRate();
                break;
            }
        }
        if (total != null) {
            Double A = total.getWorkScore();
            total.setWorkScore(workbyid.getDay()*rate + A);
            totalMapper.updateTotal(total);
        } else {
            // 如果不存在，就进行添加操作
            Total total1 = new Total();
            total1.setEmployeeId(workbyid.getUserId());
            total1.setWorkScore(workbyid.getDay()*rate);
            total1.setYearQuarter(quarter);
            totalMapper.insertTotal(total1); // 插入新的记录
        }
        if (total2 != null) {
            Double A = total2.getWorkScore();
            total2.setWorkScore(workbyid.getDay()*rate + A);
            totalMapper.updateTotal(total2);
        } else {
            // 如果不存在，就进行添加操作
            Total total3 = new Total();
            total3.setEmployeeId(workbyid.getUserId());
            total3.setWorkScore(workbyid.getDay()*rate);
            total3.setYearQuarter(year);
            totalMapper.insertTotal(total3); // 插入新的记录
        }

    }

    @Override
    public Works getWorkByYearMonth(Works works) {
        return workMapper.getWorkByYearMonth(works);
    }

    @Override
    public Integer getDept(Integer id) {
        return workMapper.getDept(id);
    }

    @Override
    public int addWorks(Integer approverId,Integer id) {
        return workMapper.addWorks(approverId,id);
    }

    @Override
    public List<Job> getJob() {
        return workMapper.getAllJob();
    }

    @Override
    public void updateJob(Job job) {
        workMapper.updateJob(job);
    }

    @Override
    public void rejectItem(Integer id) {
        int status =3;
        WorkDay workDay1 = workMapper.getWorkDayByid(id);
        workMapper.updateWork(id,status);
        WorkDay workDay = workMapper.getWorkDayByid(id);
        String yearMonthStr = workDay.getYearMonth(); // 假设返回的是"2025-02"
        String quarter = convertToQuarter(yearMonthStr);
        String year = convertToYear(yearMonthStr);
        Total total = totalMapper.selectById(workDay.getUserId(),quarter);
        Total total1 = totalMapper.selectById(workDay.getUserId(),year);
        String job = workDay.getJob();
        List<Job> allJob = workMapper.getAllJob();
        if (total != null && workDay1.getStatus() != 1) {
            double workScore = 0.0;
            // 遍历 alljobs 列表，查找与 job 匹配的项
            for (Job allJobs : allJob) {
                if (job.equals(allJobs.getName())) {
                    workScore = workDay.getDay() * allJobs.getRate();
                    break; // 找到匹配项后退出循环
                }
            }
            Double A = total.getWorkScore();
            Double B = A - workScore;
            total.setWorkScore(B);
            totalMapper.updateTotal(total);
        }
        if (total != null && workDay1.getStatus() != 1) {
            double workScore1 = 0.0;
            // 遍历 alljobs 列表，查找与 job 匹配的项
            for (Job allJobs : allJob) {
                if (job.equals(allJobs.getName())) {
                    workScore1 = workDay.getDay() * allJobs.getRate();
                    break; // 找到匹配项后退出循环
                }
            }
            Double A1 = total1.getWorkScore();
            Double B1=A1-workScore1;
            total1.setWorkScore(B1);
            totalMapper.updateTotal(total1);
        }
    }

    @Override
    public void approveItem(Integer id) {
        int status = 2;
        workMapper.updateWork(id, status);
        WorkDay workDay = workMapper.getWorkDayByid(id);
        String yearMonthStr = workDay.getYearMonth(); // 假设返回的是 "2025-02"
        String quarter = convertToQuarter(yearMonthStr);
        String year = convertToYear(yearMonthStr); // 新增方法调用
        Total total = totalMapper.selectById(workDay.getUserId(), quarter);
        String job = workDay.getJob();
        List<Job> allJob = workMapper.getAllJob();
        if (total != null ) {
            double workScore = 0.0;
            // 遍历 alljobs 列表，查找与 job 匹配的项
            for (Job allJobs : allJob) {
                if (job.equals(allJobs.getName())) {
                    workScore = workDay.getDay() * allJobs.getRate();
                    break; // 找到匹配项后退出循环
                }
            }
            Double A = total.getWorkScore();
            System.out.println(A);
            total.setWorkScore(workScore + A);
            totalMapper.updateTotal(total);
        } else {
            // 如果不存在，就进行添加操作
            double workScore = 0.0;
            Total total1 = new Total();
            for (Job allJobs : allJob) {
                if (job.equals(allJobs.getName())) {
                    workScore = workDay.getDay() * allJobs.getRate();
                    break; // 找到匹配项后退出循环
                }
            }
            total1.setEmployeeId(workDay.getUserId());
            total1.setWorkScore(workScore);
            total1.setYearQuarter(quarter);
            totalMapper.insertTotal(total1); // 插入新的记录
        }
        Total total2 = totalMapper.selectById(workDay.getUserId(), year);

        if (total2 != null) {
            double workScore1 = 0.0;
            // 遍历 alljobs 列表，查找与 job 匹配的项
            for (Job allJobs : allJob) {
                if (job.equals(allJobs.getName())) {
                    workScore1 = workDay.getDay() * allJobs.getRate();
                    break; // 找到匹配项后退出循环
                }
            }
            Double A = total2.getWorkScore();
            total2.setWorkScore(workScore1 + A);
            totalMapper.updateTotal(total2);
        } else {
            // 如果不存在，就进行添加操作
            Total total3 = new Total();
            double workScore1 = 0.0;
            // 遍历 alljobs 列表，查找与 job 匹配的项
            for (Job allJobs : allJob) {
                if (job.equals(allJobs.getName())) {
                    workScore1 = workDay.getDay() * allJobs.getRate();
                    break; // 找到匹配项后退出循环
                }
            }
            total3.setEmployeeId(workDay.getUserId());
            total3.setWorkScore(workScore1);
            total3.setYearQuarter(year);
            totalMapper.insertTotal(total3); // 插入新的记录
        }
    }

    private String convertToQuarter(String yearMonthStr) {
        String[] parts = yearMonthStr.split("-");
        if (parts.length != 2) {
            return null; // 如果格式不正确，返回 null
        }
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);
        int quarter = (month + 2) / 3; // 计算季度
        return String.format("%dQ%d", year, quarter);
    }

    private String convertToYear(String yearMonthStr) {
        String[] parts = yearMonthStr.split("-");
        if (parts.length != 2) {
            return null; // 如果格式不正确，返回 null
        }
        int year = Integer.parseInt(parts[0]);
        return String.format("%d", year); // 返回年份字符串
    }

    @Override
    public List<WorkDay> selectAuditDetail(String startMonth, String endMonth) {
        List<WorkDay> workDays = workMapper.selectAuditDetail(startMonth, endMonth);
        for (WorkDay d : workDays) {
            d.setScore(d.getDay() == null ? 0.0 : d.getDay() * d.getRate());
        }
        return workDays;
    }

    @Override
    public List<WorkDay> allWork( WorkDay workDay) {
        List<WorkDay> workDays = workMapper.allWork(workDay);
        for (WorkDay d : workDays) {
            d.setScore(d.getDay() == null ? 0.0 : d.getDay() * d.getRate());
        }
        return workDays;
    }

    @Override
    public List<WorkDay> selectAuditDetail1(String startMonth, String endMonth,Integer userId) {
        List<WorkDay> workDays = workMapper.selectAuditDetail1(startMonth, endMonth,userId);
        for (WorkDay d : workDays) {
            d.setScore(d.getDay() == null ? 0.0 : d.getDay() * d.getRate());
        }
        return workDays;
    }

    @Override
    public void saveRemark(WorkDay workDay) {
        if ("work_day".equals(workDay.getTableType())) {
            workMapper.saveWorkDayRemark(workDay.getId(), workDay.getRemark());
        } else if ("deployed_day".equals(workDay.getTableType())) {
            workMapper.saveDeployedDayRemark(workDay.getId(), workDay.getRemark());
        }
    }

    @Override
    public List<WorkDay> selectApprovedDetail(String startMonth, String endMonth) {
        List<WorkDay> workDays = workMapper.selectApprovedDetail(startMonth, endMonth);
        for (WorkDay d : workDays) {
            d.setScore(d.getDay() == null ? 0.0 : d.getDay() * d.getRate());
        }
        return workDays;
    }

}
