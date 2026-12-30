package com.ruoyi.system.mapper;

import com.ruoyi.common.pojo.QuarterlyAssessment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface QuarterlyAssessmentMapper {

    QuarterlyAssessment selectByUserAndQuarter(@Param("userId") Long userId, @Param("yearQuarter") String yearQuarter);

    void insertPoliticalScore(@Param("userId") Long userId,
                              @Param("yearQuarter") String yearQuarter,
                              @Param("core") String core);

    void updatePoliticalScoreById(@Param("id") Integer id,
                                  @Param("core") String core);

    List<QuarterlyAssessment> getAdjustmentStatisticsList(@Param("yearQuarter") String yearQuarter,
                                                          @Param("userName") String userName,
                                                          @Param("identity") String identity,
                                                          @Param("departmentName") String departmentName);

    List<QuarterlyAssessment> getYearlyAssessmentList(@Param("yearQuarter") String yearQuarter,
                                                      @Param("userName") String userName,
                                                      @Param("identity") String identity,
                                                      @Param("departmentName") String departmentName);
}
