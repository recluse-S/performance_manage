package com.ruoyi.system.service;

import com.ruoyi.common.pojo.*;

import java.util.List;
import java.util.Map;

public interface MonthlySummaryService {

    PageResponse<MonthlySummaryListVO> listPage(Map<String, Object> params);

    boolean create(MonthlySummary monthlySummary);

    MonthlySummary getById(Long id);

    boolean updateById(MonthlySummary monthlySummary);

    boolean removeById(Long id);

    boolean chacke(String month, Long userId);

    void claimTask(Long taskId, Long userId);

    void releaseTask(Long taskId, Long userId);

    void submitResult(Long taskId, Long userlistTasksId, MonthlySummaryAuditResultDTO resultDTO);

    PageResponse<MonthlySummaryListVO> listTasks(Map<String, Object> params);

    PageResponse<MonthlySummaryListVO> allMonthlyList(Map<String, Object> params);

    void recallTask(Long taskId);
}
