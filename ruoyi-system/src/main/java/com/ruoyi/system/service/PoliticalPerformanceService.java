package com.ruoyi.system.service;

import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.pojo.PageResponse;
import com.ruoyi.common.pojo.PoliticalDTO;
import com.ruoyi.common.pojo.PoliticalPerformance;
import com.ruoyi.common.pojo.PoliticalPerformanceAssessListVO;
import com.ruoyi.common.pojo.dto.PoliticalPerformanceExcelDTO;

import java.util.List;
import java.util.Map;

public interface PoliticalPerformanceService {
//    List<SysUser> getUnassessedUsers();
    void assessUser(PoliticalPerformance performance) throws ServiceException;

    void updateAssessment(PoliticalPerformance performance) throws ServiceException;

    PageResponse<PoliticalPerformance> listByUserId(Long userId, Map<String, Object> params);

    PageResponse<PoliticalPerformance> myAnnualPerformance(Long userId, Map<String, Object> params);

    PageResponse<PoliticalPerformance> list(Map<String, Object> params);

    List<PoliticalPerformanceAssessListVO> selectUserList(PoliticalDTO user);

    List<PoliticalPerformanceAssessListVO> selectPoliticalPerformanceList(PoliticalPerformance performance);

    List<PoliticalPerformanceExcelDTO> getPoliticalScoreListEXCEL(String yearQuarter);
}
