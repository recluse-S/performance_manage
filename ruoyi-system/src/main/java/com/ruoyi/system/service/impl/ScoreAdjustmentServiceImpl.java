package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.pojo.ScoreAdjustment;
import com.ruoyi.common.pojo.ScoreAdjustmentDetail;
import com.ruoyi.common.pojo.ScoreAdjustmentStatistics;
import com.ruoyi.common.pojo.dto.*;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.mapper.ScoreAdjustmentMapper;
import com.ruoyi.system.service.ScoreAdjustmentService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class ScoreAdjustmentServiceImpl implements ScoreAdjustmentService {

    @Resource
    private ScoreAdjustmentMapper scoreAdjustmentMapper;

    /**
     * 新增加扣分记录
     * @param adjustment 加扣分记录实体
     * @return 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult insertAdjustment(ScoreAdjustmentStatistics adjustment) {
        // 参数校验
        if (adjustment == null) {
            return AjaxResult.error("参数不能为空");
        }
        if (adjustment.getEmployeeId() == null) {
            return AjaxResult.error("考核人员ID不能为空");
        }
        if (StringUtils.isEmpty(adjustment.getItemCode())) {
            return AjaxResult.error("加扣分事项编码不能为空");
        }
        if (StringUtils.isEmpty(adjustment.getYearQuarter())) {
            return AjaxResult.error("年度季度不能为空");
        }
        // 上限校验  ifExceedsUpperLimit_01
        if (adjustment.getParentId() == 28 || adjustment.getParentId() == 29) {
            String year = adjustment.getYearQuarter().substring(0, 4);
            double sum = scoreAdjustmentMapper
                    .getSumExceedsScore_01(adjustment.getEmployeeId(), year);
            BigDecimal sum_01 = new BigDecimal(Double.toString(sum));
            BigDecimal total = sum_01.add(adjustment.getPoints());
            BigDecimal limit = new BigDecimal("8");
            if (total.compareTo(limit) > 0) {
                throw new ServiceException(
                        "当前信息宣传全年分数总和为 " + sum_01
                                + "，本次操作后总和为 " + total
                                + "，已超过全年上限（信息宣传全年不应超过8分）"
                );
            }
        }
        // ifExceedsUpperLimit_02
        if (adjustment.getParentId() == 31 || adjustment.getParentId() == 33) {
            String year = adjustment.getYearQuarter().substring(0, 4);
            double sum = scoreAdjustmentMapper
                    .getSumExceedsScore_02(adjustment.getEmployeeId(), year);
            BigDecimal sum_02 = new BigDecimal(Double.toString(sum));
            BigDecimal total = sum_02.add(adjustment.getPoints());
            BigDecimal limit = new BigDecimal("5");
            if (total.compareTo(limit) > 0) {
                throw new ServiceException(
                        "当前比武竞赛全年分数总和为 " + sum_02
                                + "，本次操作后总和为 " + total
                                + "，已超过全年上限（信息宣传全年不应超过5分）"
                );
            }
        }
        // 插入数据库
        int rows = scoreAdjustmentMapper.insertScoreAdjustment(adjustment);
        if (rows <= 0) {
            return AjaxResult.error("添加加扣分记录失败");
        }
        return AjaxResult.success("加扣分记录添加成功", adjustment.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AjaxResult batchInsertAdjustment(List<ScoreAdjustmentStatistics> adjustments) {
        if (CollectionUtils.isEmpty(adjustments)) {
            return AjaxResult.error("参数不能为空");
        }
        // 上限校验
        // ifExceedsUpperLimit_01
        for (ScoreAdjustmentStatistics adjustment: adjustments) {
            if (adjustment.getParentId() == 28 || adjustment.getParentId() == 29) {
                String year = adjustment.getYearQuarter().substring(0, 4);
                double sum = scoreAdjustmentMapper
                        .getSumExceedsScore_01(adjustment.getEmployeeId(), year);
                BigDecimal sum_01 = new BigDecimal(Double.toString(sum));
                BigDecimal total = sum_01.add(adjustment.getPoints());
                BigDecimal limit = new BigDecimal("8");
                if (total.compareTo(limit) > 0) {
                    String userName = scoreAdjustmentMapper.selectUserNameById(adjustment.getEmployeeId());
                    throw new ServiceException(
                            userName + "宣传全年分数总和为 " + sum_01
                                    + "，本次操作后总和为 " + total
                                    + "，已超过全年上限（信息宣传全年不应超过8分）"
                    );
                }
            }
            // ifExceedsUpperLimit_02
            if (adjustment.getParentId() == 31 || adjustment.getParentId() == 33) {
                String year = adjustment.getYearQuarter().substring(0, 4);
                double sum = scoreAdjustmentMapper
                        .getSumExceedsScore_02(adjustment.getEmployeeId(), year);
                BigDecimal sum_02 = new BigDecimal(Double.toString(sum));
                BigDecimal total = sum_02.add(adjustment.getPoints());
                BigDecimal limit = new BigDecimal("5");
                if (total.compareTo(limit) > 0) {
                    String userName = scoreAdjustmentMapper.selectUserNameById(adjustment.getEmployeeId());
                    throw new ServiceException(
                            userName + "当前比武竞赛全年分数总和为 " + sum_02
                                    + "，本次操作后总和为 " + total
                                    + "，已超过全年上限（信息宣传全年不应超过5分）"
                    );
                }
            }
        }

        try {
            int rows = scoreAdjustmentMapper.batchInsertScoreAdjustment(adjustments);
            return AjaxResult.success("成功添加" + rows + "条加扣分记录");
        } catch (Exception e) {
            throw new RuntimeException("批量添加加扣分记录异常", e);
        }
    }

    @Override
    public List<EmployeeQuarterlyScoreExcelDTO> getAdjustmentStatisticsListEXCEL(String yearQuarter) {
        return scoreAdjustmentMapper.getAdjustmentStatisticsListEXCEL(yearQuarter);
    }

    @Override
    public void updateScoreRole(String value) {
        scoreAdjustmentMapper.updateScoreRole(value);
    }

    @Override
    public String getScoreRole() {
        return scoreAdjustmentMapper.getScoreRole();
    }

    @Transactional(rollbackFor = Exception.class)
    public AjaxResult updateAdjustment(ScoreAdjustmentStatistics adjustment) {
        try {
            int rows = scoreAdjustmentMapper.updateScoreAdjustment(adjustment);
            if (rows <= 0) {
                return AjaxResult.error("修改加扣分记录失败");
            }
            return AjaxResult.success("加扣分记录修改成功");
        } catch (Exception e) {
            throw new RuntimeException("修改加扣分记录异常", e);
        }
    }

    @Override
    public List<ScoreAdjustment> getAdjustment(Long deptId) {
        return scoreAdjustmentMapper.getAdjustment(deptId);
    }

    @Override
    public List<EmployeeQuarterlyScoreDTO> getAdjustmentStatisticsList(String yearQuarter, String userName, String departmentName, String identity, String sortOrder) {
        return scoreAdjustmentMapper.getAdjustmentStatisticsList(yearQuarter, userName, departmentName, identity, sortOrder);
    }

    @Override
    public List<EmployeeQuarterlyScoreDTO> getAnnualAdjustmentStatisticsList(String yearQuarter, String userName, String departmentName) {
        return scoreAdjustmentMapper.getAnnualAdjustmentStatisticsList(yearQuarter, userName, departmentName);
    }

    @Override
    public List<ScoreAdjustmentDetail> getAdjustmentDetail(Long parentId) {
        return scoreAdjustmentMapper.getAdjustmentDetail(parentId);
    }

    @Override
    public List<AdjustmentDetailDTO> getAdjustmentStatisticsDetail(String yearQuarter, Long userId) {
        return scoreAdjustmentMapper.getAdjustmentStatisticsDetail(yearQuarter, userId);
    }

    @Override
    public List<AdjustmentDetailDTO> getAnnualMyselfAdjustmentStatisticsList(String yearQuarter, Long userId) {
        return scoreAdjustmentMapper.getAnnualMyselfAdjustmentStatisticsList(yearQuarter, userId);
    }

    @Override
    public int deleteScoreAdjustmentById(Long id) {
        return scoreAdjustmentMapper.deleteScoreAdjustmentById(id);
    }

    @Override
    public AdjustmentDetailDTO getOwnAdjustmentStatisticsDetail(Long id) {
        return scoreAdjustmentMapper.getOwnAdjustmentStatisticsDetail(id);
    }

    @Override
    public List<AdjustmentDetailDTO> getAdjustmentIndexList(String category, String deptName) {
        return scoreAdjustmentMapper.getAdjustmentIndexList(category, deptName);
    }

    @Override
    @Transactional
    public void addAdjustmentItem(AdjustmentInsertDTO dto) {
        // 转换部门名称为部门ID字符串
        if (dto.getDeptNames() != null && !dto.getDeptNames().isEmpty()) {
            List<Long> deptIds = scoreAdjustmentMapper.selectDeptIdsByNames(dto.getDeptNames());
            dto.setDepartmentId(StringUtils.join(deptIds, ","));
        }
        // 检查主表是否已存在该category
        Long existId = scoreAdjustmentMapper.selectExistAdjustment(dto.getCategory());
        if (existId == null) {
            // 不存在，先插入主表
            int count = scoreAdjustmentMapper.insertAdjustment(dto);
            if (count != 1) {
                throw new ServiceException("新增加扣分项主表失败");
            }
            existId = dto.getId();
        }
        // 插入明细表
        int count = scoreAdjustmentMapper.insertAdjustmentDetail(existId, dto);
        if (count != 1) {
            throw new ServiceException("新增加扣分项明细失败");
        }
    }

    @Override
    public int deleteAdjustmentIndexById(Long id) {
        return scoreAdjustmentMapper.deleteAdjustmentIndexById(id);
    }

    @Override
    @Transactional
    public void updateAdjustmentItem(AdjustmentUpdateDTO dto) {
        // 转换部门名称为部门ID字符串
        if (dto.getDeptNames() != null && !dto.getDeptNames().isEmpty()) {
            List<Long> deptIds = scoreAdjustmentMapper.selectDeptIdsByNames(dto.getDeptNames());
            dto.setDepartmentId(StringUtils.join(deptIds, ","));
        }
        // 更新主表
        int count = scoreAdjustmentMapper.updateAdjustment(dto);
        if (count != 1) {
            throw new ServiceException("修改加扣分项主表失败");
        }
        // 更新明细表
        count = scoreAdjustmentMapper.updateAdjustmentDetail(dto);
        if (count != 1) {
            throw new ServiceException("修改加扣分项明细失败");
        }
    }

    // 加扣分校验规则（正向和反向定性）
    @Override
    public AdjustmentResult verifyAdjustmentStatistics(String yearQuarter, Long employeeId) {

        List<AdjustmentDetailDTO> scoreList = getAdjustmentStatisticsDetail(yearQuarter, employeeId);
        List<ScoreAdjustmentDetail> adjustmentDetails = scoreAdjustmentMapper.getAdjustmentSum();

        List<String> goodList = new ArrayList<>();
        List<String> badList = new ArrayList<>();
        List<String> badHasList = new ArrayList<>();

        for (ScoreAdjustmentDetail adjustmentDetail : adjustmentDetails) {
            // 正向
            // 1、得分
            if (adjustmentDetail.getIncidentPositive().contains("若该项得分")) {
                boolean isContains = false;
                for (AdjustmentDetailDTO dto : scoreList) {
                    if (dto.getCode() != null && dto.getCode() == adjustmentDetail.getCode().longValue()) {
                        isContains = true;
                        break;
                    }
                }
                if (isContains) {
                    String positiveDesc = extractAfterColon(adjustmentDetail.getIncidentPositive());
                    if (!goodList.contains(positiveDesc)) {
                        goodList.add(positiveDesc);
                    }
                }
            }
            // 2、高于平均分
            if (Arrays.asList(22, 67, 79, 85).contains(adjustmentDetail.getCode())) {
                int[] codes = scoreAdjustmentMapper.getSameCodes(adjustmentDetail.getCode());
                BigDecimal sum = scoreAdjustmentMapper.getSumScore(codes, yearQuarter);
                int num = scoreAdjustmentMapper.getUserNums();
                BigDecimal averageScore = BigDecimal.ZERO;
                if (sum != null && num != 0) {
                    averageScore = sum.divide(new BigDecimal(num), 2, RoundingMode.HALF_UP);
                }
                BigDecimal mySum = scoreAdjustmentMapper.getMySumScore(codes, yearQuarter, employeeId);
                boolean isHigher = false;
                if (mySum != null && averageScore != null) {
                    isHigher = mySum.compareTo(averageScore) > 0;
                }
                if (isHigher) {
                    String positiveDesc = extractAfterColon(adjustmentDetail.getIncidentPositive());
                    if (!goodList.contains(positiveDesc)) {
                        goodList.add(positiveDesc);
                    }
                } else {
                    String negativeDesc = extractAfterColon(adjustmentDetail.getIncidentNegative());
                    if (!badList.contains(negativeDesc)) {
                        badList.add(negativeDesc);
                    }
                }
            }
            // 反向
            // 1、得分
            if (adjustmentDetail.getIncidentNegative().contains("若该项得分")) {
                boolean isContains = false;
                for (AdjustmentDetailDTO dto : scoreList) {
                    if (dto.getCode() != null && dto.getCode() == adjustmentDetail.getCode().longValue()) {
                        isContains = true;
                        break;
                    }
                }
                if (isContains) {
                    String negativeDesc = extractAfterColon(adjustmentDetail.getIncidentNegative());
                    if (!badList.contains(negativeDesc)) {
                        badList.add(negativeDesc);
                    }
                }
            }
            // 2、未得分
            if (adjustmentDetail.getIncidentNegative().contains("若该项不得分")) {
                for (AdjustmentDetailDTO dto : scoreList) {
                    String negativeDesc = extractAfterColon(adjustmentDetail.getIncidentNegative());
                    if (dto.getCode() != null && dto.getCode() == adjustmentDetail.getCode().longValue()) {
                        if (!badHasList.contains(negativeDesc)) {
                            badHasList.add(negativeDesc);
                            badList.remove(negativeDesc);
                        }
                    }
                    if (dto.getCode() != null && dto.getCode() != adjustmentDetail.getCode().longValue()) {
                        if (!badList.contains(negativeDesc) && !badHasList.contains(negativeDesc)) {
                            badList.add(negativeDesc);
                        }
                    }
                }
            }
        }
        return new AdjustmentResult(goodList, badList);
    }

    @Override
    public AdjustmentResult verifyAnnualMyselfAdjustmentStatistics(String yearQuarter, Long employeeId) {
        List<AdjustmentDetailDTO> scoreList = getAnnualMyselfAdjustmentStatisticsList(yearQuarter, employeeId);
        List<ScoreAdjustmentDetail> adjustmentDetails = scoreAdjustmentMapper.getAdjustmentSum();

        List<String> goodList = new ArrayList<>();
        List<String> badList = new ArrayList<>();
        List<String> badHasList = new ArrayList<>();

        for (ScoreAdjustmentDetail adjustmentDetail : adjustmentDetails) {
            // 正向
            // 1、得分
            if (adjustmentDetail.getIncidentPositive().contains("若该项得分")) {
                boolean isContains = false;
                for (AdjustmentDetailDTO dto : scoreList) {
                    if (dto.getCode() != null && dto.getCode() == adjustmentDetail.getCode().longValue()) {
                        isContains = true;
                        break;
                    }
                }
                if (isContains) {
                    String positiveDesc = extractAfterColon(adjustmentDetail.getIncidentPositive());
                    if (!goodList.contains(positiveDesc)) {
                        goodList.add(positiveDesc);
                    }
                }
            }
            // 2、高于平均分
            if (Arrays.asList(22, 67, 79, 85).contains(adjustmentDetail.getCode())) {
                int[] codes = scoreAdjustmentMapper.getSameCodes(adjustmentDetail.getCode());
                BigDecimal sum = scoreAdjustmentMapper.getAnnualSumScore(codes, yearQuarter);
                int num = scoreAdjustmentMapper.getUserNums();
                BigDecimal averageScore = BigDecimal.ZERO;
                if (sum != null && num != 0) {
                    averageScore = sum.divide(new BigDecimal(num), 2, RoundingMode.HALF_UP);
                }
                BigDecimal mySum = scoreAdjustmentMapper.getAnnualMySumScore(codes, yearQuarter, employeeId);
                boolean isHigher = false;
                if (mySum != null && averageScore != null) {
                    isHigher = mySum.compareTo(averageScore) > 0;
                }
                if (isHigher) {
                    String positiveDesc = extractAfterColon(adjustmentDetail.getIncidentPositive());
                    if (!goodList.contains(positiveDesc)) {
                        goodList.add(positiveDesc);
                    }
                } else {
                    String negativeDesc = extractAfterColon(adjustmentDetail.getIncidentNegative());
                    if (!badList.contains(negativeDesc)) {
                        badList.add(negativeDesc);
                    }
                }
            }
            // 反向
            // 1、得分
            if (adjustmentDetail.getIncidentNegative().contains("若该项得分")) {
                boolean isContains = false;
                for (AdjustmentDetailDTO dto : scoreList) {
                    if (dto.getCode() != null && dto.getCode() == adjustmentDetail.getCode().longValue()) {
                        isContains = true;
                        break;
                    }
                }
                if (isContains) {
                    String negativeDesc = extractAfterColon(adjustmentDetail.getIncidentNegative());
                    if (!badList.contains(negativeDesc)) {
                        badList.add(negativeDesc);
                    }
                }
            }
            // 2、未得分
            if (adjustmentDetail.getIncidentNegative().contains("若该项不得分")) {
                for (AdjustmentDetailDTO dto : scoreList) {
                    String negativeDesc = extractAfterColon(adjustmentDetail.getIncidentNegative());
                    if (dto.getCode() != null && dto.getCode() == adjustmentDetail.getCode().longValue()) {
                        if (!badHasList.contains(negativeDesc)) {
                            badHasList.add(negativeDesc);
                            badList.remove(negativeDesc);
                        }
                    }
                    if (dto.getCode() != null && dto.getCode() != adjustmentDetail.getCode().longValue()) {
                        if (!badList.contains(negativeDesc) && !badHasList.contains(negativeDesc)) {
                            badList.add(negativeDesc);
                        }
                    }
                }
            }
        }
        return new AdjustmentResult(goodList, badList);
    }

    @Override
    public List<SysUser> getUser() {
        return scoreAdjustmentMapper.getUser();
    }

    // 提取冒号后的字符串的辅助方法
    private String extractAfterColon(String input) {
        if (input == null) return "";
        int colonIndex = input.indexOf("：");
        return colonIndex != -1 && colonIndex < input.length() - 1
                ? input.substring(colonIndex + 1)
                : input;
    }

}
