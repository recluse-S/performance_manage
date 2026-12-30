package com.ruoyi.system.service;

import com.ruoyi.common.pojo.Total;
import com.ruoyi.common.pojo.Works;

import java.util.List;

public interface TotalaService {
    List<Total> getAll(Total total);

    void addScore(Total total);

    List<Total> getUserById(Total total);
}
