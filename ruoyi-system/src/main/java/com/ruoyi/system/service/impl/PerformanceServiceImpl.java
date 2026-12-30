package com.ruoyi.system.service.impl;

import com.ruoyi.common.pojo.Performance;
import com.ruoyi.system.mapper.PerformanceMapper;
import com.ruoyi.system.service.PerformanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

@Service
public class PerformanceServiceImpl implements PerformanceService {
    @Autowired
    private PerformanceMapper performanceMapper;

    @Override
    public List<Performance> getAll(Performance performance) {
        // 处理参与单位多选参数
        handleUnitsParameter(performance);
        // 调用Mapper查询
        return performanceMapper.getAll(performance);
    }

    /**
     * 处理参与单位参数：将前端传递的逗号分隔字符串转换为列表
     */
    private void handleUnitsParameter(Performance performance) {
        // 获取前端传递的逗号分隔字符串（如"部门A,部门B,部门C"）
        String units = performance.getUnits();

        if (StringUtils.hasText(units)) {
            // 拆分字符串为数组
            String[] unitsArray = units.split(",");
            // 转换为List并设置到实体类的unitsList属性
            List<String> unitsList = Arrays.asList(unitsArray);
            performance.setUnitsList(unitsList);

            // 清空原units属性，避免影响查询条件
            performance.setUnits(null);
        }
    }

    @Override
    public int add(Performance performance) {
        int row =  performanceMapper.add(performance);
        return row;
    }




    @Override
    public void deletePer(Integer[] ids)
    {
        for (Integer id : ids)
        {
            performanceMapper.deletePer(id);
        }
    }

    @Override
    public Performance getByPerId(Integer id) {
        return performanceMapper.getByPerId(id);
    }

    @Override
    public int updatePer(Performance performance) {
        {
            int row =  performanceMapper.updatePer(performance);
            return row;
        }
    }

    @Override
    public String getDept(Integer id) {
        return performanceMapper.getDept(id);
    }

    @Override
    public void downstatus(Integer id) {
        performanceMapper.downstatus(id);
    }

    @Override
    public void upstatus(Integer id) {
       performanceMapper.upstatus(id);
    }

    @Override
    public List<Performance> getByIds(Integer[] ids) {
        return performanceMapper.getByIds(ids);
    }

    @Override
    public String importPerformance(List<Performance> list, boolean updateSupport) {
        if (StringUtils.isEmpty(list)) {
            return "导入绩效台账数据不能为空！";
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        
        for (Performance performance : list) {
            try {
                // 处理参与单位，确保格式正确
                handlePerformanceData(performance);
                
                // 调用Mapper插入数据
                performanceMapper.add(performance);
                successNum++;
            } catch (Exception e) {
                failureNum++;
                failureMsg.append("\n").append(failureNum).append("、事项：").append(performance.getMatters()).append(" 导入失败：").append(e.getMessage());
            }
        }
        
        if (failureNum > 0) {
            failureMsg.insert(0, "，失败 " + failureNum + " 条绩效台账数据，导入信息如下：");
        }
        successMsg.append("成功导入 " + successNum + " 条绩效台账数据").append(failureMsg);
        return successMsg.toString();
    }

    @Override
    public Performance importSinglePerformance(Performance performance) {
        // 处理参与单位，确保格式正确
        handlePerformanceData(performance);
        
        // 返回处理后的数据，不直接保存，由前端补充后调用add方法
        return performance;
    }
    
    /**
     * 处理绩效台账数据，确保格式正确
     */
    private void handlePerformanceData(Performance performance) {
        // 确保参与单位格式正确
        if (performance.getUnits() != null && performance.getUnits().contains("、")) {
            // 将中文逗号替换为英文逗号
            performance.setUnits(performance.getUnits().replace("、", ","));
        }
        
        // 设置默认值
        if (StringUtils.isEmpty(performance.getStatus())) {
            performance.setStatus("未办结");
        }
        
        if (performance.getUpdateStatus() == null) {
            performance.setUpdateStatus(2); // 默认启用修改
        }
    }
}
