package com.ruoyi.common.pojo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdjustmentResult {
    private List<String> goodList;
    private List<String> badList;
}
