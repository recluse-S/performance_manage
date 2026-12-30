package com.ruoyi.web.controller.my;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.Category;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.system.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

@RestController
@RequestMapping("/category")
public class CategoryController extends BaseController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/getAll")
    public TableDataInfo getAll(Category category)
    {
        List<Category> list = categoryService.getAll(category);
        return getDataTable(list);
    }

    @PostMapping
    public AjaxResult add(@Validated @RequestBody Category category)
    {
        return toAjax(categoryService.add(category));
    }

    @DeleteMapping("/deleteCategory/{ids}")
    public AjaxResult deleteCategory(@PathVariable Integer[] ids)
    {
        categoryService.deleteCategory(ids);
        return success();
    }

    @GetMapping("/getByCategoryId/{id}")
    public AjaxResult getByCategoryId(@PathVariable Integer id)
    {
        return success(categoryService.getByCategoryId(id));
    }

    @PutMapping("updateCategory")
    public AjaxResult updateCategory(@Validated @RequestBody Category category)
    {
        return toAjax(categoryService.updateCategory(category));
    }

    @GetMapping("/selectAllCategory")
    public AjaxResult selectAllCategory()
    {
        return success(categoryService.selectAllCategory());
    }

    @PostMapping("/export")
    public void export(HttpServletResponse response, Category category)
    {
        List<Category> list = categoryService.getAll(category);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setSeq(i + 1);
        }
        ExcelUtil<Category> util = new ExcelUtil<Category>(Category.class);
        util.exportExcel(response, list, "工作类别数据");
    }
}
