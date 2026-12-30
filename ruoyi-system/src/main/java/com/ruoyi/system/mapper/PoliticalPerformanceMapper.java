package com.ruoyi.system.mapper;

import com.ruoyi.common.pojo.PoliticalDTO;
import com.ruoyi.common.pojo.PoliticalPerformance;
import com.ruoyi.common.pojo.PoliticalPerformanceAssessListVO;
import com.ruoyi.common.pojo.dto.PoliticalPerformanceExcelDTO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface PoliticalPerformanceMapper {

    int insert(PoliticalPerformance performance);

    PoliticalPerformance selectById(@Param("id") Long id);

    List<PoliticalPerformance> selectByUserId(Long userId);

    List<PoliticalPerformance> myAnnualPerformance(Map<String, Object> params);

    PoliticalPerformance selectByUserAndQuarter(@Param("userId") Long userId, @Param("yearQuarter") String yearQuarter);

    List<Long> selectAssessedUserIds(String yearQuarter);

    List<PoliticalPerformance> selectPage(Map<String, Object> params);

    int count(Map<String, Object> params);

    List<PoliticalPerformanceAssessListVO> selectUserList(PoliticalDTO user);

    List<PoliticalPerformanceExcelDTO> getPoliticalScoreListEXCEL(String yearQuarter);

    int updateById(PoliticalPerformance performance);

}