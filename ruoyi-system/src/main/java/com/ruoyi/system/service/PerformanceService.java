package com.ruoyi.system.service;


import com.ruoyi.common.pojo.Performance;

import java.util.List;

public interface PerformanceService {
    List<Performance> getAll(Performance performance);
    
    List<Performance> getByIds(Integer[] ids);

    int add(Performance performance);

    void deletePer(Integer[] ids);

    Performance getByPerId(Integer id);

    int updatePer(Performance performance);


    String getDept(Integer id);

    void downstatus(Integer id);

    void upstatus(Integer id);
    
    /**
     * 导入绩效台账数据
     * @param list 绩效台账列表
     * @param updateSupport 是否更新支持
     * @return 结果
     */
    String importPerformance(List<Performance> list, boolean updateSupport);
    
    /**
     * 导入单条绩效台账数据
     * @param performance 绩效台账
     * @return 导入结果
     */
    Performance importSinglePerformance(Performance performance);
}
