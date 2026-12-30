package com.ruoyi.web.controller.my;


import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.*;

// POI 核心类（Excel 操作）
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.net.URLEncoder;

import com.ruoyi.system.service.WorkService;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/work")
public class WorkController extends BaseController {
    @Autowired
    private WorkService workService;

    @GetMapping("/getDept/{id}")
    public Integer getDept(@PathVariable Integer id){
      return   workService.getDept(id);
    }


    @PostMapping("/addWork")
    public AjaxResult addWork(@Validated @RequestBody Works works)
    {
        Works existingWork = workService.getWorkByYearMonth(works);
        if (existingWork != null) {
            return AjaxResult.error("该工作数据已存在");
        }
        return toAjax(workService.addWork(works));
    }
 @PostMapping("/addWorks")
    public AjaxResult addWorks(@RequestParam Integer approverId,@RequestParam Integer id)
    {
        return toAjax(workService.addWorks(approverId,id));
    }

    @GetMapping("/getWork")
    public TableDataInfo getWork(Works works)
    {
        startPage();
        List<Works> list = workService.getAll(works);
        return getDataTable(list);
    }
    @DeleteMapping("/deleteWork/{ids}")
    public AjaxResult deleteWork(@PathVariable Integer[] ids)
    {
        workService.deleteWork(ids);
        return success();
    }

    @GetMapping("/month/{id}")
    public AjaxResult month(@PathVariable Integer id)
    {
        return success(workService.month(id));
    }

    @PostMapping("/addWorkDay")
    public void addWorkDay(@Validated @RequestBody List<WorkDay> WorkDays)
    {
        for (WorkDay workDay : WorkDays) {
           workService.addWorkDay(workDay);
        }
    }
    @DeleteMapping("/deleteWorkDay/{id}")
    public void deleteWorkDay(@PathVariable Integer id)
    {
        System.out.println(id);
           workService.deleteWorkDay(id);
    }


    @PostMapping("/addDeployedDay")
    public void addDeployedDay(@Validated @RequestBody List<DeployedDay> DeployedDays)
    {
        for (DeployedDay deployedDay : DeployedDays) {
            workService.addDeployedDays(deployedDay);
        }
    }

    @GetMapping("/getWorkDay/{workId}")
    public AjaxResult getWorkDay(@PathVariable Integer workId)
    {
        return success(workService.getWorkDay(workId));
    }

    @GetMapping("/getJob")
    public AjaxResult getJob()
    {
        return success(workService.getJob());
    }

    @GetMapping("/getDeployedDay/{workId}")
    public AjaxResult getDeployedDay(@PathVariable Integer workId)
    {
        return success(workService.getDeployedDay(workId));
    }

    @GetMapping("/getWorkDays")
    public AjaxResult getWorkDays(@PathVariable Integer workId)
    {
        return success(workService.getWorkDays(workId));
    }

    @DeleteMapping("/deleteDeployedDay/{id}")
    public AjaxResult deleteDeployedDay(@PathVariable Integer id)
    {
        workService.deleteDeployedDay(id);
        return success();
    }

    @PostMapping("/updateDeployedDay")
    public void updateDeployedDay(@Validated @RequestBody List<DeployedDay> DeployedDays)
    {
        Integer workId = DeployedDays.get(0).getWorkId(); // 获取 workId
        workService.deleteDeployedDay(workId); // 根据 workId 删除

        for (DeployedDay deployedDay : DeployedDays) {
            workService.addDeployedDays(deployedDay);
        }
    }

     @PostMapping("/updateWorkDay")
    public void updateWorkDay(@Validated @RequestBody List<WorkDay> WorkDays)
    {
        Integer workId = WorkDays.get(0).getWorkId(); // 获取 workId
        workService.deleteWorkDay(workId); // 根据 workId 删除

        for (WorkDay workDay : WorkDays) {
            workService.addWorkDay(workDay);
        }
    }

 @PostMapping("/updateJob")
    public void updateJob(@Validated @RequestBody Job job)
    {
            workService.updateJob(job);

    }


    @GetMapping("/grouped")
    public TableDataInfo getGroupedWorkDay(WorkDay workDay) {
        startPage();
        List<GroupedWorkDay> groupedWorkDay = workService.getGroupedWorkDay(workDay);
        return getDataTable(groupedWorkDay);
    }

    @GetMapping("/groupeds")
    public TableDataInfo getGroupedDeployedDay(WorkDay workDay) {
        startPage();
        List<GroupedWorkDay> groupedDeployedDay = workService.getGroupedDeployedDay(workDay);
        return getDataTable(groupedDeployedDay);
    }

    @GetMapping("/rejectItem/{id}")
    public void  rejectItem(@PathVariable Integer id) {
      workService.rejectItem(id);
    }

    @GetMapping("/approveItem/{id}")
    public void  approveItem(@PathVariable Integer id) {
      workService.approveItem(id);
    }

    @GetMapping("/reject/{id}")
    public void  reject(@PathVariable Integer id) {
      workService.reject(id);
    }

    @GetMapping("/approve/{id}")
    public void  approve(@PathVariable Integer id) {
      workService.approve(id);
    }

    /**
     * 竖向明细导出（已审核）
     */

    @PostMapping("/allWork")
    public TableDataInfo allWork(@RequestBody WorkDay workDay)  {
        System.out.println(workDay); // 打印 pageNum、pageSize 是否有值
        Page<?> page = PageHelper.startPage(workDay.getPageNum(), workDay.getPageSize()).setReasonable(true);
        System.out.println("分页参数：" + page.getPageNum() + "," + page.getPageSize()); // 验证分页参数是否设置成功
        List<WorkDay> allWork = workService.allWork(workDay);
        return getDataTable(allWork);
    }



    @GetMapping("/saveRemark")
    public void saveRemark(WorkDay workDay) {
        workService.saveRemark(workDay);
    }

    @PostMapping("/export/auditVertical")
    public void exportAuditVertical(WorkDay workDay, HttpServletResponse resp) throws IOException {
        // 1. 查询原始数据
        List<WorkDay> dtoList = workService.selectApprovedDetail(workDay.getStartMonth(), workDay.getEndMonth());

        // 2. 转换为导出 VO 并排序
        List<WorkDayExportVo> vos = dtoList.stream()
                .map(d -> {
                    WorkDayExportVo v = new WorkDayExportVo();
                    v.setUser(d.getUser() == null ? "" : d.getUser().trim()); // 姓名去空格
                    v.setProjectName(d.getProjectName() != null ? d.getProjectName() : "");
                    v.setYearMonth(d.getYearMonth() != null ? d.getYearMonth() : "");
                    v.setJob(d.getJob() != null ? d.getJob() : "");
                    v.setRate(d.getRate());
                    v.setDay(d.getDay());
                    // 计算单日工作量（天数 * 系数）
                    v.setScore(d.getDay() != null && d.getRate() != null ? d.getDay() * d.getRate() : 0.0);
                    v.setApproverName(d.getApproverName() != null ? d.getApproverName() : "");
                    v.setTotalScore(null); // 总工作量先置空
                    return v;
                })
                // 按姓名和项目排序（确保同一用户连续）
                .sorted(Comparator.comparing(WorkDayExportVo::getUser)
                        .thenComparing(WorkDayExportVo::getProjectName))
                .collect(Collectors.toList());

        // 3. 计算每个用户的总工作量（核心逻辑）
        Map<String, List<WorkDayExportVo>> userGroups = vos.stream()
                .collect(Collectors.groupingBy(WorkDayExportVo::getUser, LinkedHashMap::new, Collectors.toList()));
        for (List<WorkDayExportVo> userList : userGroups.values()) {
            if (userList.isEmpty()) continue;
            double total = userList.stream()
                    .mapToDouble(vo -> vo.getScore() != null ? vo.getScore() : 0.0)
                    .sum();
            userList.get(0).setTotalScore(total); // 仅首行设置总工作量
        }

        // 4. POI 生成 Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("台账");

        // 5. 创建样式
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle contentStyle = createContentStyle(workbook);

        // 6. 写入表头（总工作量调整到第7列）
        String[] headers = {"姓名", "项目名", "年月", "工作内容", "系数", "天数", "单月工作量", "总工作量", "审批人"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 7. 写入数据行（总工作量在第7列，审批人移到第8列）
        int dataRowIndex = 1;
        for (WorkDayExportVo vo : vos) {
            Row row = sheet.createRow(dataRowIndex);
            // 0-姓名
            row.createCell(0).setCellValue(vo.getUser());
            // 1-项目名
            row.createCell(1).setCellValue(vo.getProjectName());
            // 2-年月
            row.createCell(2).setCellValue(vo.getYearMonth());
            // 3-工作内容
            row.createCell(3).setCellValue(vo.getJob());
            // 4-系数
            Cell rateCell = row.createCell(4);
            rateCell.setCellValue(vo.getRate() != null ? vo.getRate() : 0.0);
            // 5-天数
            Cell dayCell = row.createCell(5);
            dayCell.setCellValue(vo.getDay() != null ? vo.getDay() : 0);
            // 6-单月工作量
            row.createCell(6).setCellValue(vo.getScore() != null ? vo.getScore() : 0.0);
            // 7-总工作量（第7列，仅首行有值）
            Cell totalCell = row.createCell(7);
            totalCell.setCellValue(vo.getTotalScore() != null ? vo.getTotalScore() : 0);
            // 8-审批人（移到第8列）
            row.createCell(8).setCellValue(vo.getApproverName());

            // 设置内容样式
            for (int i = 0; i < 9; i++) {
                row.getCell(i).setCellStyle(contentStyle);
            }
            dataRowIndex++;
        }

        // 8. 合并单元格（姓名列和总工作量列，总工作量列索引改为7）
        mergeCellsByGroup(sheet, userGroups, 0);  // 合并姓名列（索引0）
        mergeCellsByGroup(sheet, userGroups, 7);  // 合并总工作量列（索引7）

        // 9. 优化列宽
        setColumnWidths(sheet);

        // 10. 响应输出
        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("台账统计", "UTF-8");
        resp.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + fileName + ".xlsx");
        workbook.write(resp.getOutputStream());
        workbook.close();
    }

    @PostMapping("/export/auditVertical1")
    public void exportAuditVertical1(WorkDay workDay, HttpServletResponse resp) throws IOException {
        // 1. 查询原始数据
        List<WorkDay> dtoList = workService.selectAuditDetail1(workDay.getStartMonth(), workDay.getEndMonth(),workDay.getUserId());

        // 2. 转换为导出 VO 并排序
        List<WorkDayExportVo> vos = dtoList.stream()
                .map(d -> {
                    WorkDayExportVo v = new WorkDayExportVo();
                    v.setUser(d.getUser() == null ? "" : d.getUser().trim()); // 姓名去空格
                    v.setProjectName(d.getProjectName() != null ? d.getProjectName() : "");
                    v.setYearMonth(d.getYearMonth() != null ? d.getYearMonth() : "");
                    v.setJob(d.getJob() != null ? d.getJob() : "");
                    v.setRate(d.getRate());
                    v.setDay(d.getDay());
                    // 计算单日工作量（天数 * 系数）
                    v.setScore(d.getDay() != null && d.getRate() != null ? d.getDay() * d.getRate() : 0.0);
                    v.setApproverName(d.getApproverName() != null ? d.getApproverName() : "");
                    v.setTotalScore(null); // 总工作量先置空
                    return v;
                })
                // 按姓名和项目排序（确保同一用户连续）
                .sorted(Comparator.comparing(WorkDayExportVo::getUser)
                        .thenComparing(WorkDayExportVo::getProjectName))
                .collect(Collectors.toList());

        // 3. 计算每个用户的总工作量（核心逻辑）
        Map<String, List<WorkDayExportVo>> userGroups = vos.stream()
                .collect(Collectors.groupingBy(WorkDayExportVo::getUser, LinkedHashMap::new, Collectors.toList()));
        for (List<WorkDayExportVo> userList : userGroups.values()) {
            if (userList.isEmpty()) continue;
            double total = userList.stream()
                    .mapToDouble(vo -> vo.getScore() != null ? vo.getScore() : 0.0)
                    .sum();
            userList.get(0).setTotalScore(total); // 仅首行设置总工作量
        }

        // 4. POI 生成 Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("台账");

        // 5. 创建样式
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle contentStyle = createContentStyle(workbook);

        // 6. 写入表头（总工作量调整到第7列）
        String[] headers = {"姓名", "项目名", "年月", "工作内容", "系数", "天数", "单月工作量", "总工作量", "审批人"};
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }

        // 7. 写入数据行（总工作量在第7列，审批人移到第8列）
        int dataRowIndex = 1;
        for (WorkDayExportVo vo : vos) {
            Row row = sheet.createRow(dataRowIndex);
            // 0-姓名
            row.createCell(0).setCellValue(vo.getUser());
            // 1-项目名
            row.createCell(1).setCellValue(vo.getProjectName());
            // 2-年月
            row.createCell(2).setCellValue(vo.getYearMonth());
            // 3-工作内容
            row.createCell(3).setCellValue(vo.getJob());
            // 4-系数
            Cell rateCell = row.createCell(4);
            rateCell.setCellValue(vo.getRate() != null ? vo.getRate() : 0.0);
            // 5-天数
            Cell dayCell = row.createCell(5);
            dayCell.setCellValue(vo.getDay() != null ? vo.getDay() : 0);
            // 6-单日工作量
            row.createCell(6).setCellValue(vo.getScore() != null ? vo.getScore() : 0.0);
            // 7-总工作量（第7列，仅首行有值）
            Cell totalCell = row.createCell(7);
            totalCell.setCellValue(vo.getTotalScore() != null ? vo.getTotalScore() : 0);
            // 8-审批人（移到第8列）
            row.createCell(8).setCellValue(vo.getApproverName());

            // 设置内容样式
            for (int i = 0; i < 9; i++) {
                row.getCell(i).setCellStyle(contentStyle);
            }
            dataRowIndex++;
        }

        // 8. 合并单元格（姓名列和总工作量列，总工作量列索引改为7）
        mergeCellsByGroup(sheet, userGroups, 0);  // 合并姓名列（索引0）
        mergeCellsByGroup(sheet, userGroups, 7);  // 合并总工作量列（索引7）

        // 9. 优化列宽
        setColumnWidths(sheet);

        // 10. 响应输出
        resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        resp.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("台账统计", "UTF-8");
        resp.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + fileName + ".xlsx");
        workbook.write(resp.getOutputStream());
        workbook.close();
    }

    // 按用户组合并指定列
    private void mergeCellsByGroup(Sheet sheet, Map<String, List<WorkDayExportVo>> userGroups, int colIndex) {
        int startRow = 1; // 数据行从第1行开始（0是表头）
        for (List<WorkDayExportVo> group : userGroups.values()) {
            int rowCount = group.size();
            if (rowCount <= 1) {
                startRow += rowCount;
                continue; // 单行无需合并
            }
            // 合并范围：startRow 到 startRow + rowCount - 1
            CellRangeAddress region = new CellRangeAddress(
                    startRow,
                    startRow + rowCount - 1,
                    colIndex,
                    colIndex
            );
            sheet.addMergedRegion(region);
            startRow += rowCount;
        }
    }

    // 设置列宽（调整总工作量列和审批人列宽度）
    private void setColumnWidths(Sheet sheet) {
        // 列宽单位：1/256个字符宽度
        int[] columnWidths = {
                15 * 256,  // 0-姓名
                25 * 256,  // 1-项目名
                12 * 256,  // 2-年月
                30 * 256,  // 3-工作内容
                10 * 256,  // 4-系数
                10 * 256,  // 5-天数
                15 * 256,  // 6-单日工作量
                15 * 256,  // 7-总工作量（第7列）
                15 * 256   // 8-审批人（移到第8列）
        };

        // 应用列宽设置
        for (int i = 0; i < columnWidths.length; i++) {
            sheet.setColumnWidth(i, columnWidths[i]);
        }
    }

    // 表头样式（加粗居中+边框）
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        // 设置边框
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        return style;
    }

    // 内容样式（居中+边框+自动换行）
    private CellStyle createContentStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        style.setWrapText(true); // 自动换行
        // 设置边框
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 11);
        style.setFont(font);
        return style;
    }
}
