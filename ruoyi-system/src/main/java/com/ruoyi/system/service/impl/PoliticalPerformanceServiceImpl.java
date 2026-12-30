package com.ruoyi.system.service.impl;

import com.ruoyi.common.annotation.DataScope;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.pojo.*;
import com.ruoyi.common.pojo.dto.PoliticalPerformanceExcelDTO;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.mapper.PoliticalPerformanceMapper;
import com.ruoyi.system.mapper.QuarterlyAssessmentMapper;
import com.ruoyi.system.mapper.SysUserMapper;
import com.ruoyi.system.service.PoliticalPerformanceService;
import com.ruoyi.system.service.QuarterlyAssessmentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class PoliticalPerformanceServiceImpl implements PoliticalPerformanceService {

    @Autowired
    private PoliticalPerformanceMapper politicalPerformanceMapper;

    @Autowired
    private QuarterlyAssessmentMapper quarterlyAssessmentMapper;

    @Autowired
    private SysUserMapper userMapper;

//    @Override
//    public List<SysUser> getUnassessedUsers() {
//        String currentQuarter = DateUtils.getCurrentYearQuarter();
//        List<Long> assessedIds = politicalPerformanceMapper.selectAssessedUserIds(currentQuarter);
//        return userMapper.selectUsersNotInIds(assessedIds);
//    }

    @Transactional
    @Override
    public void assessUser(PoliticalPerformance performance) {
        // 检查是否已存在评分
        PoliticalPerformance exist = politicalPerformanceMapper.selectByUserAndQuarter(
                performance.getUserId(),
                performance.getYearQuarter()
        );
        if (exist != null) {
            throw new ServiceException("该用户本季度已评分");
        }
        performance.setVoteTime(new Date());
        int result = politicalPerformanceMapper.insert(performance);

        // 检查该职员本季度是否存在季度评分记录
        QuarterlyAssessment quarter = quarterlyAssessmentMapper.selectByUserAndQuarter(
                performance.getUserId(),
                performance.getYearQuarter()
        );
        if (ObjectUtils.isEmpty(quarter)){
            quarterlyAssessmentMapper.insertPoliticalScore
                    (performance.getUserId(), performance.getYearQuarter(), performance.getCore());
        } else {
            quarterlyAssessmentMapper.updatePoliticalScoreById
                    (quarter.getId(), performance.getCore());
        }

        if (result != 1) {
            throw new ServiceException("评分提交失败");
        }
    }

    @Transactional
    @Override
    public void updateAssessment(PoliticalPerformance performance) {
        // 验证评分记录是否存在
        if (performance.getId() == null) {
            throw new ServiceException("评分ID不能为空");
        }
        
        PoliticalPerformance exist = politicalPerformanceMapper.selectById(performance.getId());
        if (exist == null) {
            throw new ServiceException("评分记录不存在");
        }
        
        // 更新政治表现评分表
        performance.setVoteTime(new Date());
        int result = politicalPerformanceMapper.updateById(performance);
        
        if (result != 1) {
            throw new ServiceException("评分修改失败");
        }
        
        // 同步更新季度考核表中的政治表现分
        QuarterlyAssessment quarter = quarterlyAssessmentMapper.selectByUserAndQuarter(
                exist.getUserId(),
                exist.getYearQuarter()
        );
        if (quarter != null) {
            quarterlyAssessmentMapper.updatePoliticalScoreById(
                    quarter.getId(), 
                    performance.getCore()
            );
        }
    }

    @Override
    public PageResponse<PoliticalPerformance> listByUserId(Long userId, Map<String, Object> params) {
        // 设置分页参数，确保 offset 是有效的数值
        Integer page = Integer.parseInt(params.get("page").toString());
        Integer limit = Integer.parseInt(params.get("limit").toString());
        Integer offset = (page - 1) * limit;
        LoginUser loginUser = SecurityUtils.getLoginUser();
        // 查询数据
        params.put("offset", offset);
        params.put("limit", limit);
        params.put("userId", userId);
        List<PoliticalPerformance> list = politicalPerformanceMapper.selectPage(params);

        // 查询总记录数
        int total = politicalPerformanceMapper.count(params);

        // 创建分页结果
        PageResponse<PoliticalPerformance> result = new PageResponse<>();
        result.setRows(list);
        result.setTotal(total);

        return result;
    }

    @Override
    public PageResponse<PoliticalPerformance> myAnnualPerformance(Long userId, Map<String, Object> params) {
        // 查询数据
        params.put("userId", userId);
        List<PoliticalPerformance> list = politicalPerformanceMapper.myAnnualPerformance(params);
        // 创建分页结果
        PageResponse<PoliticalPerformance> result = new PageResponse<>();
        result.setRows(list);
        return result;
    }

    @Override
    public PageResponse<PoliticalPerformance> list(Map<String, Object> params) {
        // 设置分页参数，确保 offset 是有效的数值
        Integer page = Integer.parseInt(params.get("page").toString());
        Integer limit = Integer.parseInt(params.get("limit").toString());
        Integer offset = (page - 1) * limit;
        LoginUser loginUser = SecurityUtils.getLoginUser();
        // 查询数据
        params.put("offset", offset);
        params.put("limit", limit);
        List<PoliticalPerformance> list = politicalPerformanceMapper.selectPage(params);

        // 查询总记录数
        int total = politicalPerformanceMapper.count(params);

        // 创建分页结果
        PageResponse<PoliticalPerformance> result = new PageResponse<>();
        result.setRows(list);
        result.setTotal(total);

        return result;
    }

    @Override
    @DataScope(deptAlias = "d", userAlias = "u")
    public List<PoliticalPerformanceAssessListVO> selectUserList(PoliticalDTO user) {
        // 如果前端未传递季度参数，则使用当前季度
        if (user.getSelectedQuarter() == null || user.getSelectedQuarter().isEmpty()) {
            user.setSelectedQuarter(getCurrentQuarter());
        }

        user.setCurrentQuarter(getCurrentQuarter());
        return politicalPerformanceMapper.selectUserList(user);
    }

    @Override
    public List<PoliticalPerformanceAssessListVO> selectPoliticalPerformanceList(PoliticalPerformance politicalPerformance) {
        PoliticalDTO politicalDTO = new PoliticalDTO();
        BeanUtils.copyProperties(politicalPerformance,politicalDTO);
        return politicalPerformanceMapper.selectUserList(politicalDTO);
    }

    @Override
    public List<PoliticalPerformanceExcelDTO> getPoliticalScoreListEXCEL(String yearQuarter) {
        return politicalPerformanceMapper.getPoliticalScoreListEXCEL(yearQuarter);
    }

    /**
     * 获取当前季度（格式：2025Q1）
     */
    public static String getCurrentQuarter() {
        LocalDate now = LocalDate.now();
        int year = now.getYear();
        int quarter = (now.getMonthValue() + 2) / 3;
        return year + "Q" + quarter;
    }

    /**
     * 获取季度列表（当前季度及未来几个季度）
     */
    public static List<String> getQuarterOptions(int count) {
        List<String> quarters = new ArrayList<>();
        LocalDate date = LocalDate.now();

        for (int i = 0; i < count; i++) {
            int quarterNumber = (date.getMonthValue() - 1) / 3 + 1 + i;
            int year = date.getYear() + (quarterNumber - 1) / 4;
            int q = (quarterNumber - 1) % 4 + 1;

            quarters.add(year + "Q" + q);
        }

        return quarters;
    }

    /**
     * 获取下一季度
     */
    public static String getNextQuarter(String currentQuarter) {
        String[] parts = currentQuarter.split("Q");
        int year = Integer.parseInt(parts[0]);
        int quarter = Integer.parseInt(parts[1]);

        if (quarter == 4) {
            return (year + 1) + "Q1";
        } else {
            return year + "Q" + (quarter + 1);
        }
    }

    /**
     * 格式化季度显示
     */
    public static String formatQuarter(String quarter) {
        String[] parts = quarter.split("Q");
        return parts[0] + "年第" + parts[1] + "季度";
    }
}

