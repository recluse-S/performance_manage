package com.ruoyi.web.controller.my;

import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.ScoreAdjustment;
import com.ruoyi.common.pojo.ScoreAdjustmentDetail;
import com.ruoyi.common.pojo.ScoreAdjustmentStatistics;
import com.ruoyi.common.pojo.dto.*;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.service.ScoreAdjustmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/scoreAdjustment")
@Api(tags = "加扣分模块")
public class ScoreAdjustmentController extends BaseController {

    @Resource
    private ScoreAdjustmentService scoreAdjustmentService;

    @GetMapping("/getAdjustment")
    @ApiOperation("获取加扣分项")
    public AjaxResult getAdjustment() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        Long deptId = loginUser.getDeptId();
        List<ScoreAdjustment> adjustments = scoreAdjustmentService.getAdjustment(deptId);
        return AjaxResult.success(adjustments);
    }

    @GetMapping("/getAdjustmentDetail")
    @ApiOperation("获取加扣分子项")
    public AjaxResult getAdjustmentDetail(@RequestParam Long parentId) {
        List<ScoreAdjustmentDetail> adjustmentDetails = scoreAdjustmentService.getAdjustmentDetail(parentId);
        return AjaxResult.success(adjustmentDetails);
    }

    // 季度
    @GetMapping("/getAdjustmentStatisticsList")
    @ApiOperation("获取加扣分初始化列表")
    public TableDataInfo getAdjustmentStatisticsList(
            @RequestParam String yearQuarter,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String departmentName,
            @RequestParam(required = false) String identity,
            @RequestParam(required = false) String sortOrder,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);  // 启动分页
        List<EmployeeQuarterlyScoreDTO> list = scoreAdjustmentService
                .getAdjustmentStatisticsList(yearQuarter, userName, departmentName, identity, sortOrder);
        return getDataTable(list);  // 返回分页数据
    }

    // 季度
    @GetMapping("/getAdjustmentStatisticsListEXCEL")
    @ApiOperation("导出加扣分excel表")
    public TableDataInfo getAdjustmentStatisticsListEXCEL(
            @RequestParam String yearQuarter,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);  // 启动分页
        List<EmployeeQuarterlyScoreExcelDTO> list = scoreAdjustmentService
                .getAdjustmentStatisticsListEXCEL(yearQuarter);
        return getDataTable(list);  // 返回分页数据
    }

    // 年度
    @GetMapping("/getAnnualAdjustmentStatisticsList")
    @ApiOperation("获取加扣分初始化列表")
    public TableDataInfo getAnnualAdjustmentStatisticsList(
            @RequestParam String yearQuarter,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String departmentName,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);  // 启动分页
        List<EmployeeQuarterlyScoreDTO> list = scoreAdjustmentService
                .getAnnualAdjustmentStatisticsList(yearQuarter, userName, departmentName);
        return getDataTable(list);  // 返回分页数据
    }

    // 季度
    @GetMapping("/getAdjustmentStatisticsDetail")
    @ApiOperation("获取个人加扣分初始化列表")
    public TableDataInfo getAdjustmentStatisticsDetail(
            @RequestParam String yearQuarter,
            @RequestParam Long userId) {
        List<AdjustmentDetailDTO> list = scoreAdjustmentService
                .getAdjustmentStatisticsDetail(yearQuarter, userId);
        return getDataTable(list);
    }

    // 年度
    @GetMapping("/getAnnualAdjustmentStatisticsDetail")
    @ApiOperation("获取个人加扣分初始化列表")
    public TableDataInfo getAnnualAdjustmentStatisticsDetail(
            @RequestParam String yearQuarter,
            @RequestParam Long userId) {
        List<AdjustmentDetailDTO> list = scoreAdjustmentService
                .getAnnualMyselfAdjustmentStatisticsList(yearQuarter, userId);
        return getDataTable(list);
    }

    @PostMapping("/insertAdjustment")
    @ApiOperation("新增加扣分项")
    public AjaxResult insertAdjustment(@RequestBody ScoreAdjustmentStatistics adjustment) {
        try {
            // 1. 获取当前登录用户信息
            LoginUser loginUser = SecurityUtils.getLoginUser();
            if (loginUser == null) {
                return AjaxResult.error("用户未登录或登录已过期");
            }
            // 2. 设置创建人信息
            adjustment.setDepartmentId(loginUser.getDeptId().intValue());
            // 3. 验证必要参数
            if (adjustment.getEmployeeId() == null || adjustment.getItemCode() == null
                    || adjustment.getReason() == null || adjustment.getYearQuarter() == null) {
                return AjaxResult.error("缺少必要参数：employeeId、itemCode、reason或yearQuarter");
            }
            // 4. 调用Service层保存数据
            scoreAdjustmentService.insertAdjustment(adjustment);
            // 5. 返回成功响应
            return AjaxResult.success("加扣分项添加成功");
        } catch (Exception e) {
            return AjaxResult.error("添加加扣分项失败：" + e.getMessage());
        }
    }

    @PostMapping("/batchInsertAdjustment")
    @ApiOperation("批量新增加扣分项")
    public AjaxResult batchInsertAdjustment(@RequestBody List<ScoreAdjustmentStatistics> adjustments) {
        try {
            LoginUser loginUser = SecurityUtils.getLoginUser();
            if (loginUser == null) {
                return AjaxResult.error("用户未登录或登录已过期");
            }
            // 批量设置部门ID
            adjustments.forEach(adj -> adj.setDepartmentId(loginUser.getDeptId().intValue()));
            return scoreAdjustmentService.batchInsertAdjustment(adjustments);
        } catch (Exception e) {
            return AjaxResult.error("批量添加加扣分项失败：" + e.getMessage());
        }
    }

    @PostMapping("/updateAdjustment")
    @ApiOperation("修改加扣分项")
    public AjaxResult updateAdjustment(@RequestBody ScoreAdjustmentStatistics adjustment) {
        try {
            // 1. 获取当前登录用户信息
            LoginUser loginUser = SecurityUtils.getLoginUser();
            if (loginUser == null) {
                return AjaxResult.error("用户未登录或登录已过期");
            }
            // 2. 验证必要参数
            if (adjustment.getId() == null) {
                return AjaxResult.error("缺少必要参数：id");
            }
            // 4. 调用Service层更新数据
            scoreAdjustmentService.updateAdjustment(adjustment);
            // 5. 返回成功响应
            return AjaxResult.success("加扣分项修改成功");
        } catch (Exception e) {
            return AjaxResult.error("修改加扣分项失败：" + e.getMessage());
        }
    }

    @GetMapping("/deleteAdjustmentStatistics")
    @ApiOperation("删除加扣分项")
    public AjaxResult deleteAdjustmentStatistics(@RequestParam Long id) {
        // 调用服务层进行物理删除
        int result = scoreAdjustmentService.deleteScoreAdjustmentById(id);
        return result > 0 ? AjaxResult.success() : AjaxResult.error("删除失败");
    }

    @GetMapping("/getOwnAdjustmentStatisticsDetail")
    @ApiOperation("获取加扣分具体详情")
    public AjaxResult getOwnAdjustmentStatisticsDetail(@RequestParam Long id) {
        AdjustmentDetailDTO result = scoreAdjustmentService
                .getOwnAdjustmentStatisticsDetail(id);
        return AjaxResult.success(result);
    }

    // 季度
    @GetMapping("/getMyselfAdjustmentStatisticsList")
    @ApiOperation("获取加扣分初始化列表")
    public TableDataInfo getMyselfAdjustmentStatisticsList(@RequestParam String yearQuarter) {
        Long userId = SecurityUtils.getLoginUser().getUserId();
        List<AdjustmentDetailDTO> list = scoreAdjustmentService
                .getAdjustmentStatisticsDetail(yearQuarter, userId);
        return getDataTable(list);  // 返回分页数据
    }

    // 年度
    @GetMapping("/getAnnualMyselfAdjustmentStatisticsList")
    @ApiOperation("获取加扣分初始化列表")
    public TableDataInfo getAnnualMyselfAdjustmentStatisticsList(@RequestParam String yearQuarter) {
        Long userId = SecurityUtils.getLoginUser().getUserId();
        List<AdjustmentDetailDTO> list = scoreAdjustmentService
                .getAnnualMyselfAdjustmentStatisticsList(yearQuarter, userId);
        return getDataTable(list);  // 返回分页数据
    }

    // 季度
    @GetMapping("/getSelfAdjustmentStatisticsList")
    @ApiOperation("获取加扣分初始化列表")
    public TableDataInfo getSelfAdjustmentStatisticsList(@RequestParam String yearQuarter, @RequestParam Long employeeId) {
        List<AdjustmentDetailDTO> list = scoreAdjustmentService
                .getAdjustmentStatisticsDetail(yearQuarter, employeeId);
        return getDataTable(list);  // 返回分页数据
    }

    // 年度
    @GetMapping("/getAnnualSelfAdjustmentStatisticsList")
    @ApiOperation("获取加扣分初始化列表")
    public TableDataInfo getAnnualSelfAdjustmentStatisticsList(@RequestParam String yearQuarter, @RequestParam Long employeeId) {
        List<AdjustmentDetailDTO> list = scoreAdjustmentService
                .getAnnualMyselfAdjustmentStatisticsList(yearQuarter, employeeId);
        return getDataTable(list);  // 返回分页数据
    }

    // 评价列表
    // 季度
    @GetMapping("/verifyAdjustmentStatistics")
    @ApiOperation("获取加扣分校验列表")
    public AdjustmentResult verifyAdjustmentStatistics(@RequestParam String yearQuarter, @RequestParam Long employeeId) {
        return scoreAdjustmentService.verifyAdjustmentStatistics(yearQuarter, employeeId);
    }

    @GetMapping("/verifyMyselfAdjustmentStatistics")
    @ApiOperation("获取加扣分校验列表")
    public AdjustmentResult verifyMyselfAdjustmentStatistics(@RequestParam String yearQuarter) {
        Long employeeId = SecurityUtils.getLoginUser().getUserId();
        return scoreAdjustmentService.verifyAdjustmentStatistics(yearQuarter, employeeId);
    }

    // 年度
    @GetMapping("/verifyAnnualAdjustmentStatistics")
    @ApiOperation("获取加扣分校验列表")
    public AdjustmentResult verifyAnnualAdjustmentStatistics(@RequestParam String yearQuarter, @RequestParam Long employeeId) {
        return scoreAdjustmentService.verifyAnnualMyselfAdjustmentStatistics(yearQuarter, employeeId);
    }

    @GetMapping("/verifyAnnualMyselfAdjustmentStatistics")
    @ApiOperation("获取加扣分校验列表")
    public AdjustmentResult verifyAnnualMyselfAdjustmentStatistics(@RequestParam String yearQuarter) {
        Long employeeId = SecurityUtils.getLoginUser().getUserId();
        return scoreAdjustmentService.verifyAnnualMyselfAdjustmentStatistics(yearQuarter, employeeId);
    }

    @GetMapping("/getAdjustmentIndexList")
    @ApiOperation("获取加扣分指标列表")
    public TableDataInfo getAdjustmentIndexList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String deptName) {
        PageHelper.startPage(pageNum, pageSize);  // 启动分页
        List<AdjustmentDetailDTO> list = scoreAdjustmentService.getAdjustmentIndexList(category, deptName);
        return getDataTable(list);  // 返回分页数据
    }

    @PostMapping("/addAdjustmentItem")
    @ApiOperation("新增加扣分项")
    public AjaxResult addAdjustmentItem(@Valid @RequestBody AdjustmentInsertDTO dto) {
        scoreAdjustmentService.addAdjustmentItem(dto);
        return AjaxResult.success("加扣分指标添加成功");
    }

    @PostMapping("/updateAdjustmentItem")
    @ApiOperation("修改加扣分项")
    public AjaxResult updateAdjustmentItem(@Valid @RequestBody AdjustmentUpdateDTO dto) {
        scoreAdjustmentService.updateAdjustmentItem(dto);
        return AjaxResult.success("加扣分项修改成功");
    }

    @DeleteMapping("/adjustment/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        try {
            int result = scoreAdjustmentService.deleteAdjustmentIndexById(id);
            if (result > 0) {
                return AjaxResult.success("删除成功");
            } else {
                return AjaxResult.error("删除失败，记录可能不存在");
            }
        } catch (Exception e) {
            return AjaxResult.error("删除失败：" + e.getMessage());
        }
    }

    @GetMapping("/getUser")
    public List<SysUser> getAll(){
        return scoreAdjustmentService.getUser();
    }

    @PostMapping("/updateScoreRole")
    @ApiOperation("修改加扣分状态")
    public AjaxResult updateScoreRole(@RequestBody Map<String, String> params) {
        String value = params.get("value");
        scoreAdjustmentService.updateScoreRole(value);
        return AjaxResult.success("加扣分状态修改成功");
    }

    @GetMapping("/getScoreRole")
    @ApiOperation("获取加扣分状态")
    public AjaxResult getScoreRole() {
        return AjaxResult.success(
                scoreAdjustmentService.getScoreRole()
        );
    }
}


