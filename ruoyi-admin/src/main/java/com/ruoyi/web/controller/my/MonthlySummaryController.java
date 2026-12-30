package com.ruoyi.web.controller.my;

import com.alibaba.fastjson2.JSON;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.pojo.*;
import com.ruoyi.common.pojo.MonthlySummaryAuditResultDTO;
import com.ruoyi.common.pojo.MonthlySummaryListVO;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.service.MonthlySummaryService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/monthlySummary")
public class MonthlySummaryController {

    @Autowired
    private MonthlySummaryService monthlySummaryService;

    @GetMapping("/list")
    public AjaxResult getList(@RequestParam Map<String, Object> params) {
        PageResponse<MonthlySummaryListVO> page = monthlySummaryService.listPage(params);
        return AjaxResult.success(page);
    }

    @GetMapping("/checkSubmission")
    public AjaxResult checkSubmission(@RequestParam String month) {
        // 获取当前登录用户
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long userId = loginUser.getUserId();

        // 查询当月是否已有提交
        boolean exists = monthlySummaryService.chacke(month,userId);

        return AjaxResult.success().put("hasSubmitted", exists);
    }

    @PostMapping
    public AjaxResult create(@RequestBody MonthlySummary monthlySummary) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        String username = loginUser.getUsername();
        Long userId = loginUser.getUserId();
        // 将 items 转换为 JSON 字符串存储到 completedWork 字段
        if (monthlySummary.getItems() != null) {
            monthlySummary.setCompletedWork(JSON.toJSONString(monthlySummary.getItems()));
        }
        monthlySummary.setCreateBy(username);
        monthlySummary.setUserId(userId);
        monthlySummary.setCreateTime(new Date());
        monthlySummary.setUpdateTime(new Date());
        boolean result = monthlySummaryService.create(monthlySummary);
        return result ? AjaxResult.success() : AjaxResult.error();
    }

    @GetMapping("/{id}")
    public AjaxResult getDetail(@PathVariable Long id) {
        MonthlySummary summary = monthlySummaryService.getById(id);
        return AjaxResult.success(summary);
    }

    @PutMapping("/{id}")
    public AjaxResult update(@PathVariable Long id, @RequestBody MonthlySummary monthlySummary) {
        monthlySummary.setId(id);
        // 将 items 转换为 JSON 字符串存储到 completedWork 字段
        if (monthlySummary.getItems() != null) {
            monthlySummary.setCompletedWork(JSON.toJSONString(monthlySummary.getItems()));
        }
        monthlySummary.setUpdateTime(new Date());
        boolean result = monthlySummaryService.updateById(monthlySummary);
        return result ? AjaxResult.success() : AjaxResult.error();
    }

    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        return monthlySummaryService.removeById(id) ? AjaxResult.success() : AjaxResult.error();
    }

    @GetMapping("/tasks")
    @ApiOperation("获取审核任务列表")
//    @PreAuthorize("@ss.hasPermi('audit:task:list')")
    public AjaxResult listTasks(@RequestParam Map<String, Object> params) {
        PageResponse<MonthlySummaryListVO> page  = monthlySummaryService.listTasks(params);
        return AjaxResult.success(page);
    }

    @GetMapping("/allMonthlyList")
    @ApiOperation("获取全部月小结模块列表")
    public AjaxResult allMonthlyList(@RequestParam Map<String, Object> params) {
        PageResponse<MonthlySummaryListVO> page  = monthlySummaryService.allMonthlyList(params);
        return AjaxResult.success(page);
    }

    @PostMapping("/tasks/{taskId}/claim")
    @ApiOperation("提交审核")
//    @PreAuthorize("@ss.hasPermi('audit:task:claim')")
    public AjaxResult claimTask(@PathVariable Long taskId) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        monthlySummaryService.claimTask(taskId, loginUser.getUserId());
        return AjaxResult.success("提交成功");
    }

    @PostMapping("/tasks/{taskId}/recall")
    @ApiOperation("提交审核")
//    @PreAuthorize("@ss.hasPermi('audit:task:claim')")
    public AjaxResult recallTask(@PathVariable Long taskId) {
        monthlySummaryService.recallTask(taskId);
        return AjaxResult.success("提交成功");
    }

    @PostMapping("/tasks/{taskId}/release")
    @ApiOperation("释放审核任务")
//    @PreAuthorize("@ss.hasPermi('audit:task:release')")
    public AjaxResult releaseTask(@PathVariable Long taskId) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        monthlySummaryService.releaseTask(taskId, loginUser.getUserId());
        return AjaxResult.success("任务释放成功");
    }

    @PostMapping("/tasks/{taskId}/result")
    @ApiOperation("提交审核结果")
//    @PreAuthorize("@ss.hasPermi('audit:task:submit')")
    public AjaxResult submitResult(
            @PathVariable Long taskId,
            @RequestBody MonthlySummaryAuditResultDTO resultDTO
    ) {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        monthlySummaryService.submitResult(taskId, loginUser.getUserId(), resultDTO);
        return AjaxResult.success("审核结果已提交");
    }





}
