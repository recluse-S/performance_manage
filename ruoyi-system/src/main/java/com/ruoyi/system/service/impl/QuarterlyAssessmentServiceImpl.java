package com.ruoyi.system.service.impl;

import com.ruoyi.common.pojo.QuarterlyAssessment;
import com.ruoyi.system.mapper.QuarterlyAssessmentMapper;
import com.ruoyi.system.service.QuarterlyAssessmentService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class QuarterlyAssessmentServiceImpl implements QuarterlyAssessmentService {

    @Resource
    QuarterlyAssessmentMapper quarterlyAssessmentMapper;

    @Override
    public List<QuarterlyAssessment> getQuarterlyAssessmentList
            (String yearQuarter, String userName, String identity, String departmentName) {
        return quarterlyAssessmentMapper.getAdjustmentStatisticsList(yearQuarter, userName, identity, departmentName);
    }

    @Override
    public List<QuarterlyAssessment> getYearlyAssessmentList(
            String yearQuarter, String userName, String identity, String departmentName) {
        return quarterlyAssessmentMapper.getYearlyAssessmentList(yearQuarter, userName, identity, departmentName);
    }
}
