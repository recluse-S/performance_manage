package com.ruoyi.system.service;

import com.ruoyi.common.pojo.QuarterlyAssessment;

import java.util.List;

public interface QuarterlyAssessmentService {

    List<QuarterlyAssessment> getQuarterlyAssessmentList(String yearQuarter,
                                                         String userName,
                                                         String identity,
                                                         String departmentName);

    List<QuarterlyAssessment> getYearlyAssessmentList(String yearQuarter,
                                                      String userName,
                                                      String identity,
                                                      String departmentName);
}
