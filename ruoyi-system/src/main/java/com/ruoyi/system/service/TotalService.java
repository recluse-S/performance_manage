package com.ruoyi.system.service;

import com.ruoyi.common.pojo.Total;
import com.ruoyi.common.pojo.Works;

import java.util.List;

public interface TotalService {
    List<Total> getAll(Total total);

    void addScore(Total total);

    List<Total> getUserById(Total total);

    void saveRemark(Total total);
}
