package com.ruoyi.web.controller.my;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.Performance;
import com.ruoyi.common.pojo.Works;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.service.PerformanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/performance")
public class PerformanceController extends BaseController {

    @Autowired
    private PerformanceService perfomanceService;

    @GetMapping("/getAll")
    public TableDataInfo getAll(Performance performance)
    {
        startPage();
        List<Performance> list = perfomanceService.getAll(performance);
        return getDataTable(list);
    }

    @GetMapping("/getDept/{id}")
    public String getDept(@PathVariable Integer id){
        return  perfomanceService.getDept(id);
    }

    @PostMapping
    public AjaxResult add(@Validated @RequestBody Performance performance)
    {

        return toAjax(perfomanceService.add(performance));
    }

    @DeleteMapping("/deletePer/{ids}")
    public AjaxResult deletePer(@PathVariable Integer[] ids)
    {
        perfomanceService.deletePer(ids);
        return success();
    }

    @GetMapping("/getByPerId/{id}")
    public AjaxResult getByPerId(@PathVariable Integer id)
    {

        return success(perfomanceService.getByPerId(id));
    }

    @GetMapping("/downstatus/{id}")
    public void downstatus(@PathVariable Integer id)
    {

        perfomanceService.downstatus(id);
    }

     @GetMapping("/upstatus/{id}")
    public void upstatus(@PathVariable Integer id)
    {

        perfomanceService.upstatus(id);
    }

    @PutMapping("updatePer")
    public AjaxResult updatePer(@Validated @RequestBody Performance performance)
    {
        return toAjax(perfomanceService.updatePer(performance));
    }

    @PostMapping("/export")
    public void export(HttpServletResponse response, Performance performance, @RequestParam(required = false) String ids)
    {
        List<Performance> list;
        // 如果有ids参数，优先根据ids导出
        if (StringUtils.isNotEmpty(ids)) {
            String[] idArray = ids.split(",");
            Integer[] idIntArray = new Integer[idArray.length];
            for (int i = 0; i < idArray.length; i++) {
                idIntArray[i] = Integer.parseInt(idArray[i]);
            }
            list = perfomanceService.getByIds(idIntArray);
        } else {
            list = perfomanceService.getAll(performance);
        }
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setSeq(i + 1);
        }
        ExcelUtil<Performance> util = new ExcelUtil<Performance>(Performance.class);
        util.exportExcel(response, list, "台账统计");
    }

    @PostMapping("/import")
    public AjaxResult importData(MultipartFile file, @RequestParam(required = false, defaultValue = "false") boolean updateSupport, @RequestParam(required = false, defaultValue = "false") boolean single)
    {
        try {
            ExcelUtil<Performance> util = new ExcelUtil<Performance>(Performance.class);
            List<Performance> list = util.importExcel(file.getInputStream());
            String message = "";
            System.out.println(list);
            if (single) {
                // 单条导入，返回处理后的数据
                if (list.isEmpty()) {
                    return AjaxResult.error("导入数据不能为空");
                }
                Performance performance = perfomanceService.importSinglePerformance(list.get(0));
                return AjaxResult.success(performance);
            } else {
                // 多条导入，直接保存
                message = perfomanceService.importPerformance(list, updateSupport);
                return AjaxResult.success(message);
            }
        } catch (Exception e) {
            return AjaxResult.error("导入失败：" + e.getMessage());
        }
    }

}
