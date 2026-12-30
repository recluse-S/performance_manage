package com.ruoyi.system.service.impl;

import com.ruoyi.common.pojo.Total;
import com.ruoyi.common.pojo.Works;
import com.ruoyi.system.mapper.TotalMapper;
import com.ruoyi.system.service.TotalService;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TotalServiceImpl implements TotalService {
    @Autowired
    private TotalMapper totalMapper;
    @Override
    public List<Total> getAll(Total total) {
        return totalMapper.getAll(total);
    }


    @Override
    public void addScore(Total total) {
        List<Total> all = totalMapper.getAll(total);
        // 找出工作量最高的总分
        double maxWorkload = Double.NEGATIVE_INFINITY;
        for (Total alls : all) {
            double workload = alls.getWorkScore();
            if (workload > maxWorkload) {
                maxWorkload = workload;
            }
        }

        // 计算并设置每个人员的得分
        for (Total alls : all) {
            double workload = alls.getWorkScore();
            // 避免除以0的情况
            if (maxWorkload > 0) {
                // 计算得分，工作量最高的得20分，其他按比例计算
                double score = (workload / maxWorkload) * 20;
                System.out.println(score);
                alls.setWorkloadScore(score); // 假设有一个设置得分的方法
                totalMapper.updateTotal(alls);
            }
        }
    }

    @Override
    public List<Total> getUserById(Total total) {
        return totalMapper.getUserById(total);
    }

    @Override
    public void saveRemark(Total total) {
        totalMapper.saveRemark(total);
    }


}
