package com.ruoyi.web.controller.my;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.QuarterlyAssessment;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.system.service.ISysDictDataService;
import com.ruoyi.system.service.QuarterlyAssessmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.util.List;

@RestController
@RequestMapping("/quarterlyAssessment")
@Api(tags = "季度成绩汇总模块")
public class QuarterlyAssessmentController extends BaseController {

    @Resource
    QuarterlyAssessmentService quarterlyAssessmentService;

    @Autowired
    private ISysDictDataService dictDataService;


    @GetMapping("/getQuarterlyAssessmentList")
    @ApiOperation("获取季度总成绩列表")
    public TableDataInfo getAdjustmentStatisticsList(
            @RequestParam String yearQuarter,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String identity,
            @RequestParam(required = false) String departmentName) {
        List<QuarterlyAssessment> list = quarterlyAssessmentService
                .getQuarterlyAssessmentList(yearQuarter, userName, identity, departmentName);
        return getDataTable(list);
    }

    @GetMapping("/getYearlyAssessmentList")
    @ApiOperation("获取年度度总成绩列表")
    public TableDataInfo getYearlyAssessmentList(
            @RequestParam String yearQuarter,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String identity,
            @RequestParam(required = false) String departmentName) {
        List<QuarterlyAssessment> list = quarterlyAssessmentService
                .getYearlyAssessmentList(yearQuarter, userName, identity, departmentName);
        return getDataTable(list);
    }

    @GetMapping("/getMyselfQuarterlyAssessment")
    @ApiOperation("获取个人季度总成绩")
    public TableDataInfo getMyselfQuarterlyAssessment(@RequestParam String yearQuarter) {
        String userName = SecurityUtils.getLoginUser().getUsername();
        List<QuarterlyAssessment> list = quarterlyAssessmentService
                .getQuarterlyAssessmentList(yearQuarter, userName, null, null);
        return getDataTable(list);  // 返回分页数据
    }

    @GetMapping("/getMyselfYearlyAssessment")
    @ApiOperation("获取个人年度总成绩")
    public TableDataInfo getMyselfYearlyAssessment(@RequestParam String yearQuarter) {
        String userName = SecurityUtils.getLoginUser().getUsername();
        List<QuarterlyAssessment> list = quarterlyAssessmentService
                .getYearlyAssessmentList(yearQuarter, userName, null, null);
        return getDataTable(list);  // 返回分页数据
    }

    @GetMapping("/exportQuarterlyAssessment")
    @ApiOperation("导出季度考核列表")
    public void exportQuarterlyAssessment(
            @RequestParam String yearQuarter,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String identity,
            @RequestParam(required = false) String departmentName,
            HttpServletResponse response) throws IOException {
        List<QuarterlyAssessment> list = quarterlyAssessmentService
                .getQuarterlyAssessmentList(yearQuarter, userName, identity, departmentName);
        exportAssessmentData(list, "季度考核列表_" + yearQuarter + ".xlsx", response);
    }

    @GetMapping("/exportYearlyAssessment")
    @ApiOperation("导出年度考核列表")
    public void exportYearlyAssessment(
            @RequestParam String yearQuarter,
            @RequestParam(required = false) String userName,
            @RequestParam(required = false) String identity,
            @RequestParam(required = false) String departmentName,
            HttpServletResponse response) throws IOException {
        List<QuarterlyAssessment> list = quarterlyAssessmentService
                .getYearlyAssessmentList(yearQuarter, userName, identity, departmentName);
        exportAssessmentData(list, "年度考核列表_" + yearQuarter + ".xlsx", response);
    }

    /**
     * 公共导出方法
     */
    private void exportAssessmentData(List<QuarterlyAssessment> list, String fileName, HttpServletResponse response) throws IOException {
        if (CollectionUtils.isEmpty(list)) {
            response.setContentType("application/json");
            response.getWriter().write("{\"code\":500,\"msg\":\"没有可导出的数据\"}");
            return;
        }

        // 设置响应头
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + URLEncoder.encode(fileName, "UTF-8"));

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(fileName.substring(0, fileName.indexOf('.')));

            // 创建样式
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);

            // 创建表头
            createHeaderRow(sheet, headerStyle);

            // 填充数据
            fillDataRows(sheet, dataStyle, list);

            // 调整列宽
            autoSizeColumns(sheet);

            // 写入响应流
            workbook.write(response.getOutputStream());
        } catch (Exception e) {
            response.reset();
            response.setContentType("application/json");
            response.getWriter().write("{\"code\":500,\"msg\":\"导出失败\"}");
        }
    }

    /**
     * 创建表头样式
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        return headerStyle;
    }

    /**
     * 创建数据样式
     */
    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle dataStyle = workbook.createCellStyle();
        dataStyle.setDataFormat(workbook.createDataFormat().getFormat("0.000"));
        return dataStyle;
    }

    /**
     * 创建表头行
     */
    private void createHeaderRow(Sheet sheet, CellStyle headerStyle) {
        Row headerRow = sheet.createRow(0);
        String[] headers = {"姓名", "所属部门", "人员身份", "政治表现得分", "工作实绩得分",
                "加扣分项得分", "民主测评得分", "总分"};

        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
    }

    /**
     * 填充数据行
     */
    private void fillDataRows(Sheet sheet, CellStyle dataStyle, List<QuarterlyAssessment> list) {
        int rowNum = 1;
        for (QuarterlyAssessment item : list) {
            Row row = sheet.createRow(rowNum++);

            // 姓名
            row.createCell(0).setCellValue(item.getUserName() != null ? item.getUserName() : "");

            // 所属部门
            row.createCell(1).setCellValue(item.getDepartmentName() != null ? item.getDepartmentName() : "");

            // 人员身份
            String identity = dictDataService.selectDictLabel("sys_user_identity", item.getIdentity());
            row.createCell(2).setCellValue(identity != null ? identity : "");

            // 政治表现得分
            setNumericCellValue(row.createCell(3), item.getPoliticalScore(), dataStyle);

            // 工作实绩得分
            BigDecimal workloadScore = BigDecimal.valueOf(item.getWorkloadScore() != null ? item.getWorkloadScore() : 0.0);
            BigDecimal quiltScore = item.getQuiltScore() != null ? item.getQuiltScore() : BigDecimal.ZERO;
            setNumericCellValue(row.createCell(4), workloadScore.add(quiltScore), dataStyle);

            // 加扣分项得分
            setNumericCellValue(row.createCell(5), item.getBonusPoints(), dataStyle);

            // 民主测评得分
            setNumericCellValue(row.createCell(6), item.getDemocraticScore(), dataStyle);

            // 总分
            setNumericCellValue(row.createCell(7), item.getTotalScore(), dataStyle);
        }
    }

    /**
     * 设置数值型单元格
     */
    private void setNumericCellValue(Cell cell, Number value, CellStyle style) {
        if (value != null) {
            cell.setCellValue(value.doubleValue());
            cell.setCellStyle(style);
        }
    }

    /**
     * 自动调整列宽
     */
    private void autoSizeColumns(Sheet sheet) {
        for (int i = 0; i < 7; i++) {  // 7列数据
            sheet.autoSizeColumn(i);
            // 防止自动调整列宽失效
            sheet.setColumnWidth(i, Math.min(sheet.getColumnWidth(i) + 1024, 20 * 256));
        }
    }

}
