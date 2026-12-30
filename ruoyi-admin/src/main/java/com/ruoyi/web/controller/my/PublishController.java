package com.ruoyi.web.controller.my;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.*;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.service.PublishService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/publish")
public class PublishController extends BaseController {

    @Autowired
    private PublishService publishService;

    @GetMapping("/getAll")
    public TableDataInfo getAll(Publish publish) {
        startPage();
        List<Publish> list = publishService.getAll(publish);
        return getDataTable(list);
    }

    @GetMapping("/getAll1")
    public TableDataInfo getAll1(Publish publish) {
        startPage();
        List<Publish> list = publishService.getAll1(publish);
        return getDataTable(list);
    }

    @GetMapping("/handleAdd/{id}")
    public void  handleAdd(@PathVariable Integer id) {
        publishService.handleAdd(id);
    }

    @GetMapping("/sets/{id}")
    public void  sets(@PathVariable Integer id) {
        publishService.sets(id);
    }

    @GetMapping("/handleDelete/{id}")
    public void  handleDelete(@PathVariable Integer id) {
        publishService.handleDelete(id);
    }

    @GetMapping("/getone/{id}")
    public Publish  getone(@PathVariable Integer id){
       Publish publish = publishService.getone(id);
       return publish;
    }

    @GetMapping("/getAll2")
    public TableDataInfo getAll2(Publish publish){
        startPage();
        List<Publish> list = publishService.getAll2(publish);
        return getDataTable(list);
    }

    @GetMapping("/getDE")
    public List<Publish> getDE(Publish publish){
        List<Publish> list = publishService.getDE(publish);
        return list;
    }

    @GetMapping("/getmyDE")
    public List<DemocraticEvaluation> getmyDE(DemocraticEvaluation democraticEvaluation){
        List<DemocraticEvaluation> list = publishService.getmyDE(democraticEvaluation);
        return list;
    }

    @GetMapping("/getallpublish")
       public List<DemocraticEvaluation> getallpublish(DemocraticEvaluation democraticEvaluation){
           List<DemocraticEvaluation> list = publishService.getallpublish(democraticEvaluation);
           return list;
       }

    @GetMapping("/getmyLe")
      public List<Publish> getmyLe(Publish publish){
          List<Publish> list = publishService.getmyLe(publish);
          return list;
      }

    @DeleteMapping("/deletePublic/{ids}")
    public AjaxResult deletePublic(@PathVariable Integer[] ids) {
        publishService.deletePublic(ids);
        return success();
    }

    @GetMapping("/getDemoList")
    public TableDataInfo getDemoList(DemocraticEvaluation democraticEvaluation) {
        startPage();
        List<DemocraticEvaluation> list = publishService.getDemoList(democraticEvaluation);
        return getDataTable(list);
    }

    @PostMapping("/addPublish")
    public AjaxResult addPublish(@Validated @RequestBody Publish publish) {
        int i =   publishService.addPublish(publish);
        if (i==0){
            return AjaxResult.error("当前季度已存在");
        }
        return AjaxResult.success("添加成功");
    }

    @PostMapping("/addPublish1")
    public AjaxResult addPublish1(@Validated @RequestBody List<Publish> publishs) {
        for (Publish publish : publishs) {
            int i = publishService.addPublish1(publish);
        }
        return AjaxResult.success("添加成功");
    }

    @PostMapping("/submitEvaluation")
    public AjaxResult submitEvaluation(@RequestParam Integer id,@RequestParam Integer userId,@RequestParam Integer voterId,@RequestParam Integer evaluationRating) {
        if (evaluationRating == 4) {
            int i = publishService.checkExcellenceRate(id, voterId);
            if (i == 1) {
                return AjaxResult.error("当前季度优秀率不能超过50%");
            }
        }
        publishService.submitEvaluation(id,userId,voterId,evaluationRating);
        return AjaxResult.success("评分成功");
    }

    @GetMapping("/getExcellenceRate")
    public int getExcellenceRate(@RequestParam Integer id ,@RequestParam Integer voterId) {
        return publishService.getExcellenceRate(id,voterId);
    }

    @PostMapping("/submitEvaluation1")
    public AjaxResult submitEvaluation1(@RequestParam(required = false) Integer rnId,
                                        @RequestParam(required = false) Integer userId,
                                        @RequestParam(required = false) Integer leaderId,
                                        @RequestParam(required = false) Double evaluationRating) {
        if (rnId == null || userId == null || leaderId == null || evaluationRating == null) {
            return AjaxResult.error("参数不能为空：rnId, userId, leaderId, evaluationRating 均为必填参数");
        }
        publishService.submitEvaluation1(rnId, userId, leaderId, evaluationRating);
        return AjaxResult.success("评分成功");
    }

    @GetMapping("/getExcellenceRate1")
    public int getExcellenceRate1(@RequestParam Integer id,@RequestParam Integer voterId) {
        return publishService.getExcellenceRate1(id,voterId);
    }

    @PostMapping("/export")
    public void export(HttpServletResponse response, Publish publish) {
        List<PublishVO> list = publishService.getexport(publish);
        ExcelUtil<PublishVO> util = new ExcelUtil<PublishVO>(PublishVO.class);
        util.exportExcel(response, list, "台账统计");
    }

}