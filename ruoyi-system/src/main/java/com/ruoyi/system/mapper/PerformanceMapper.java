package com.ruoyi.system.mapper;

import com.ruoyi.common.pojo.Performance;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PerformanceMapper {
    List<Performance> getAll(Performance performance);
    
    List<Performance> getByIds(Integer[] ids);

    int add(Performance performance);

    void deletePer(Integer id);

    Performance getByPerId(Integer id);

    int updatePer(Performance performance);


    String getDept(Integer id);

    void downstatus(Integer id);

    void upstatus(Integer id);
}
