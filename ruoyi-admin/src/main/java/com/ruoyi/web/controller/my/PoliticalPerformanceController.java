package com.ruoyi.web.controller.my;

import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.*;
import com.ruoyi.common.pojo.PoliticalDTO;
import com.ruoyi.common.pojo.PoliticalPerformanceAssessListVO;
import com.ruoyi.common.pojo.dto.PoliticalPerformanceExcelDTO;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.service.PoliticalPerformanceService;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.ruoyi.common.utils.PageUtils.startPage;

@RestController
@RequestMapping("/performance/political")
public class PoliticalPerformanceController extends BaseController {

    @Autowired
    private PoliticalPerformanceService performanceService;

    // 考核人员查看待评分列表
//    @PreAuthorize("@ss.hasRole('assessor')")
    @GetMapping("/assess/list")
    public AjaxResult assessList(@RequestParam Map<String, Object> params) {
        PageResponse<PoliticalPerformance> list = performanceService.list(params);
        return AjaxResult.success(list);
    }

    // 提交评分
//    @PreAuthorize("@ss.hasRole('assessor')")
    @PostMapping("/assess")
    public AjaxResult assess(@RequestBody PoliticalPerformance performance) {
        performance.setAssessId(SecurityUtils.getUserId());
//        performance.setYearQuarter(DateUtils.getCurrentYearQuarter());
        performance.setVoteTime(new Date());
        performanceService.assessUser(performance);
        return AjaxResult.success();
    }

    // 修改评分
//    @PreAuthorize("@ss.hasRole('assessor')")
    @PutMapping("/assess")
    public AjaxResult updateAssess(@RequestBody PoliticalPerformance performance) {
        performance.setAssessId(SecurityUtils.getUserId());
        performanceService.updateAssessment(performance);
        return AjaxResult.success("评分修改成功");
    }

    @PostMapping("/export")
    public void export(HttpServletResponse response,  PoliticalPerformance performance) {
        List<PoliticalPerformanceAssessListVO> list = performanceService.selectPoliticalPerformanceList(performance);
        ExcelUtil<PoliticalPerformanceAssessListVO> util = new ExcelUtil<PoliticalPerformanceAssessListVO>(PoliticalPerformanceAssessListVO.class);
        util.exportExcel(response, list, "政治表现考核数据");
    }
//    @PostMapping("/export")
//    public void export(HttpServletResponse response, SysRole role)
//    {
//        List<SysRole> list = roleService.selectRoleList(role);
//        ExcelUtil<SysRole> util = new ExcelUtil<SysRole>(SysRole.class);
//        util.exportExcel(response, list, "角色数据");
//    }
    // 被考核人员查看自己得分
//    @PreAuthorize("@ss.hasRole('assessed')")
    @GetMapping("/my")
    public AjaxResult myPerformance(@RequestParam Map<String, Object> params) {
//        startPage();
        PageResponse<PoliticalPerformance> list = performanceService.listByUserId(SecurityUtils.getUserId(),params);
        return AjaxResult.success(list);
    }

    @GetMapping("/myYear")
    public AjaxResult myAnnualPerformance(@RequestParam Map<String, Object> params) {
//        startPage();
        PageResponse<PoliticalPerformance> list = performanceService.myAnnualPerformance(SecurityUtils.getUserId(),params);
        return AjaxResult.success(list);
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam Map<String, Object> params) {
        // 从请求参数中提取分页参数
        Integer pageNum = Integer.parseInt(params.getOrDefault("pageNum", "1").toString());
        Integer pageSize = Integer.parseInt(params.getOrDefault("pageSize", "10").toString());

        // 设置分页参数
        PageHelper.startPage(pageNum, pageSize);

        // 创建 PoliticalDTO 对象并设置参数/quarterlyAssessment/getQuarterlyAssessmentList
        PoliticalDTO user = new PoliticalDTO();
        user.setSelectedQuarter(params.get("selectedQuarter").toString());
        user.setPhonenumber(params.getOrDefault("phonenumber", "").toString());
        user.setUserName(params.getOrDefault("userName", "").toString());
        user.setDeptName(params.getOrDefault("deptName", "").toString());

        // 查询用户列表
        List<PoliticalPerformanceAssessListVO> list = performanceService.selectUserList(user);

        // 返回分页数据
        return getDataTable(list);
    }

    @ApiOperation("导出政治表现excel表")
    @GetMapping("/getPoliticalScoreListEXCEL")
    public TableDataInfo getPoliticalScoreListEXCEL(
            @RequestParam String yearQuarter,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);  // 启动分页
        List<PoliticalPerformanceExcelDTO> list = performanceService
                .getPoliticalScoreListEXCEL(yearQuarter);
        return getDataTable(list);  // 返回分页数据
    }

}
