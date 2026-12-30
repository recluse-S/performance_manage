package com.ruoyi.web.controller.my;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.*;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.service.PublishaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/publisha")
public class PublishaController extends BaseController {

    @Autowired
    private PublishaService publishaService;

    @GetMapping("/getAll")
    public TableDataInfo getAll(Publish publish) {
        startPage();
        List<Publish> list = publishaService.getAll(publish);
        return getDataTable(list);
    }

    @GetMapping("/getAll1")
    public TableDataInfo getAll1(Publish publish) {
        startPage();
        List<Publish> list = publishaService.getAll1(publish);
        return getDataTable(list);
    }

    @GetMapping("/getAll2")
    public TableDataInfo getAll2(Publish publish) {
        startPage();
        List<Publish> list = publishaService.getAll2(publish);
        return getDataTable(list);
    }

    @GetMapping("/getone/{id}")
    public Publish  getone(@PathVariable Integer id) {
        Publish publish = publishaService.getone(id);
        return publish;
    }

    @GetMapping("/handleAdd/{id}")
    public void  handleAdd(@PathVariable Integer id) {
        publishaService.handleAdd(id);
    }

    @GetMapping("/sets/{id}")
    public void  sets(@PathVariable Integer id) {
        publishaService.sets(id);
    }

    @GetMapping("/handleDelete/{id}")
    public void  handleDelete(@PathVariable Integer id) {
        publishaService.handleDelete(id);
    }

    @GetMapping("/getDE")
    public List<Publish> getDE(Publish publish) {
        List<Publish> list = publishaService.getDE(publish);
        return list;
    }

    @GetMapping("/getmyDE")
    public List<DemocraticEvaluation> getmyDE(DemocraticEvaluation democraticEvaluation){
        List<DemocraticEvaluation> list = publishaService.getmyDE(democraticEvaluation);
        return list;
    }

    @GetMapping("/getallpublish")
    public List<DemocraticEvaluation> getallpublish(DemocraticEvaluation democraticEvaluation){
        List<DemocraticEvaluation> list = publishaService.getallpublish(democraticEvaluation);
        return list;
    }

    @GetMapping("/getmyLe")
    public List<Publish> getmyLe(Publish publish){
        List<Publish> list = publishaService.getmyLe(publish);
        return list;
    }

    @DeleteMapping("/deletePublic/{ids}")
    public AjaxResult deletePublic(@PathVariable Integer[] ids) {
        publishaService.deletePublic(ids);
        return success();
    }

    @GetMapping("/getDemoList")
    public TableDataInfo getDemoList(DemocraticEvaluation democraticEvaluation){
        startPage();
        List<DemocraticEvaluation> list = publishaService.getDemoList(democraticEvaluation);
        return getDataTable(list);
    }

    @PostMapping("/addPublish")
    public AjaxResult addPublish(@Validated @RequestBody Publish publish) {
        int i =   publishaService.addPublish(publish);
        if (i==0){
            return AjaxResult.error("当前季度已存在");
        }
        return AjaxResult.success("添加成功");
    }

    @PostMapping("/addPublish1")
    public AjaxResult addPublish1(@Validated @RequestBody List<Publish> publishs) {
        for (Publish publish : publishs) {
            int i = publishaService.addPublish1(publish);
        }
        return AjaxResult.success("添加成功");
    }

    @PostMapping("/submitEvaluation")
    public AjaxResult submitEvaluation(@RequestParam Integer id,
                                       @RequestParam Integer userId,
                                       @RequestParam Integer voterId,
                                       @RequestParam Integer evaluationRating) {
        if (evaluationRating == 4) {
            int i = publishaService.checkExcellenceRate(id, voterId);
            if (i == 1) {
                return AjaxResult.error("当前季度优秀率不能超过50%");
            }
        }
        publishaService.submitEvaluation(id,userId,voterId,evaluationRating);
        return AjaxResult.success("评分成功");
    }

    @GetMapping("/getExcellenceRate")
    public int getExcellenceRate(@RequestParam Integer id ,@RequestParam Integer voterId) {
        return publishaService.getExcellenceRate(id,voterId);
    }

    @GetMapping("/getExcellenceRate1")
    public int getExcellenceRate1(@RequestParam Integer id ,@RequestParam Integer voterId) {
        return publishaService.getExcellenceRate1(id,voterId);
    }

    @PostMapping("/submitEvaluation1")
    public AjaxResult submitEvaluation1(@RequestParam Integer rnId,
                                        @RequestParam Integer userId,
                                        @RequestParam Integer leaderId,
                                        @RequestParam Double evaluationRating) {
        publishaService.submitEvaluation1(rnId,userId,leaderId,evaluationRating);
        return AjaxResult.success("评分成功");
    }

    @PostMapping("/export")
    public void export(HttpServletResponse response, Publish publish) {
        List<PublishVO> list = publishaService.getexport(publish);
        ExcelUtil<PublishVO> util = new ExcelUtil<PublishVO>(PublishVO.class);
        util.exportExcel(response, list, "台账统计");
    }

}