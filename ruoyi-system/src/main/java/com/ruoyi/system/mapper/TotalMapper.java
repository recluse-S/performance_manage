package com.ruoyi.system.mapper;

import com.ruoyi.common.pojo.Total;
import com.ruoyi.common.pojo.Works;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TotalMapper {
    List<Total> getAll(Total total);

    Total selectById(@Param("id") Integer id, @Param("yearQuarter") String yearQuarter);

    void updateTotal(Total total);

    void insertTotal(Total total);

    List<Total> getUserById(Total total);

    void saveRemark(Total total);
}
