package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.pojo.*;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.system.mapper.MonthlySummaryMapper;
import com.ruoyi.system.service.MonthlySummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;

@Service
public class MonthlySummaryServiceImpl implements MonthlySummaryService {

    @Autowired
    private MonthlySummaryMapper monthlySummaryMapper;

    @Override
    public PageResponse<MonthlySummaryListVO> listPage(Map<String, Object> params) {
        // 设置分页参数，确保 offset 是有效的数值
        Integer page = Integer.parseInt(params.get("page").toString());
        Integer limit = Integer.parseInt(params.get("limit").toString());
        Integer offset = (page - 1) * limit;
        LoginUser loginUser = SecurityUtils.getLoginUser();
//        String username = loginUser.getUsername();
        Long userId = loginUser.getUserId();
        // 查询数据
        params.put("offset", offset);
        params.put("limit", limit);
        params.put("userId", userId);
        List<MonthlySummaryListVO> list = monthlySummaryMapper.selectPage(params);

        // 查询总记录数
        int total = monthlySummaryMapper.count(params);

        // 创建分页结果
        PageResponse<MonthlySummaryListVO> result = new PageResponse<>();
        result.setRows(list);
        result.setTotal(total);

        return result;
    }

    @Override
    public boolean create(MonthlySummary monthlySummary) {
        Long userId = SecurityUtils.getLoginUser().getUserId();
        // 校验用户本月是否已提交报告
        MonthlySummary existingSummary = monthlySummaryMapper.selectByUseridAndMonth(userId, monthlySummary.getYearMonth());
        if (existingSummary != null) {
            throw new ServiceException("本月报告已提交，不可重复提交");
        }
        return monthlySummaryMapper.insert(monthlySummary) > 0;
    }

    @Override
    public MonthlySummary getById(Long id) {
        return monthlySummaryMapper.selectById(id);
    }

    @Override
    public boolean updateById(MonthlySummary monthlySummary) {
        return monthlySummaryMapper.updateById(monthlySummary) > 0;
    }

    @Override
    public boolean removeById(Long id) {
        return monthlySummaryMapper.deleteById(id) > 0;
    }

    @Override
    public boolean chacke(String month, Long userId) {
        return monthlySummaryMapper.check(month,userId)>0? true:false;
    }

    @Override
    public void claimTask(Long taskId, Long userId) {
        MonthlySummary task = monthlySummaryMapper.selectById(taskId);
        if (task == null) {
            throw new ServiceException("任务不存在");
        }
        task.setStatus("pending");
        task.setUpdateTime(new Date());
        monthlySummaryMapper.updateByIdAll(task);
    }

    @Override
    public void recallTask(Long taskId) {
        MonthlySummary task = monthlySummaryMapper.selectById(taskId);
        task.setStatus("draft");
        task.setUpdateTime(new Date());
        monthlySummaryMapper.updateByIdAll(task);
    }

    @Override
    public void releaseTask(Long taskId, Long userId) {
        MonthlySummary task = checkTaskOwner(taskId, userId);
        task.setStatus("draft");
        task.setApproverId(null);
        task.setUpdateTime(new Date());
        monthlySummaryMapper.updateByIdAll(task);
    }

    @Override
    public void submitResult(Long taskId, Long userId, MonthlySummaryAuditResultDTO resultDTO) {
        MonthlySummary task = checkTaskOwner(taskId, userId);

        if ("approve".equals(resultDTO.getResult())) {
            task.setStatus("approved");
        } else if ("reject".equals(resultDTO.getResult())) {
            if (StringUtils.isBlank(resultDTO.getReason())) {
                throw new ServiceException("驳回原因不能为空");
            }
            task.setStatus("rejected");
            task.setReason(resultDTO.getReason());
        }

        task.setUpdateTime(new Date());
        monthlySummaryMapper.updateByIdAll(task);
    }

    @Override
    public PageResponse<MonthlySummaryListVO> listTasks(Map<String, Object> params) {
        // 设置分页参数，确保 offset 是有效的数值
        Integer page = Integer.parseInt(params.get("page").toString());
        Integer limit = Integer.parseInt(params.get("limit").toString());
        if (params.get("status").toString().equals("draft")){
            params.put("filter","draft");
        }
        if (params.get("status").toString().equals("pending")){
            params.put("filter","pending,rejected,approved");
        }

        Integer offset = (page - 1) * limit;
        LoginUser loginUser = SecurityUtils.getLoginUser();
//        String username = loginUser.getUsername();
        Long userId = loginUser.getUserId();
        // 查询数据
        params.put("approverId", userId);
        params.put("offset", offset);
        params.put("limit", limit);
//        List<MonthlySummaryListVO> list = monthlySummaryMapper.listTasks(params);
        List<MonthlySummaryListVO> list = monthlySummaryMapper.selectPage(params);

        // 查询总记录数
        int total = monthlySummaryMapper.count(params);

        // 创建分页结果
        PageResponse<MonthlySummaryListVO> result = new PageResponse<>();
        result.setRows(list);
        result.setTotal(total);

        return result;
    }

    @Override
    public PageResponse<MonthlySummaryListVO> allMonthlyList(Map<String, Object> params) {
        // 设置分页参数，确保 offset 是有效的数值
        int page = Integer.parseInt(params.get("page").toString());
        int limit = Integer.parseInt(params.get("limit").toString());

        Integer offset = (page - 1) * limit;

        // 查询数据
        params.put("offset", offset);
        params.put("limit", limit);
        List<MonthlySummaryListVO> list = monthlySummaryMapper.allMonthlyList(params);

        // 查询总记录数
        int total = monthlySummaryMapper.countAllMonthlyList(params);

        // 创建分页结果
        PageResponse<MonthlySummaryListVO> result = new PageResponse<>();
        result.setRows(list);
        result.setTotal(total);

        return result;
    }

    private MonthlySummary checkTaskOwner(Long taskId, Long userId) {
        MonthlySummary task = monthlySummaryMapper.selectById(taskId);

        if (task == null) {
            throw new ServiceException("任务不存在");
        }

        if (!userId.equals(task.getApproverId())) {
            throw new ServiceException("无权操作此任务");
        }

        return task;
    }
    // 额外的方法可以根据需要实现
}