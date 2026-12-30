package com.ruoyi.system.service;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.pojo.ScoreAdjustment;
import com.ruoyi.common.pojo.ScoreAdjustmentDetail;
import com.ruoyi.common.pojo.ScoreAdjustmentStatistics;
import com.ruoyi.common.pojo.dto.*;

import java.util.List;

public interface ScoreAdjustmentService {

    AjaxResult insertAdjustment(ScoreAdjustmentStatistics adjustment);

    AjaxResult updateAdjustment(ScoreAdjustmentStatistics adjustment);

    List<ScoreAdjustmentDetail> getAdjustmentDetail(Long parentId);

    List<ScoreAdjustment> getAdjustment(Long deptId);

    List<EmployeeQuarterlyScoreDTO> getAdjustmentStatisticsList(String yearQuarter, String userName, String departmentName, String identity, String sortOrder);

    List<EmployeeQuarterlyScoreDTO> getAnnualAdjustmentStatisticsList(String yearQuarter, String userName, String departmentName);

    List<AdjustmentDetailDTO> getAdjustmentStatisticsDetail(String yearQuarter, Long userId);

    List<AdjustmentDetailDTO> getAnnualMyselfAdjustmentStatisticsList(String yearQuarter, Long userId);

    int deleteScoreAdjustmentById(Long id);

    AdjustmentDetailDTO getOwnAdjustmentStatisticsDetail(Long id);

    List<AdjustmentDetailDTO> getAdjustmentIndexList(String category, String deptName);

    void addAdjustmentItem(AdjustmentInsertDTO dto);

    int deleteAdjustmentIndexById(Long id);

    void updateAdjustmentItem(AdjustmentUpdateDTO dto);

    AdjustmentResult verifyAdjustmentStatistics(String yearQuarter, Long employeeId);

    AdjustmentResult verifyAnnualMyselfAdjustmentStatistics(String yearQuarter, Long employeeId);

    List<SysUser> getUser();

    AjaxResult batchInsertAdjustment(List<ScoreAdjustmentStatistics> adjustments);

    List<EmployeeQuarterlyScoreExcelDTO> getAdjustmentStatisticsListEXCEL(String yearQuarter);

    void updateScoreRole(String value);

    String getScoreRole();
}
