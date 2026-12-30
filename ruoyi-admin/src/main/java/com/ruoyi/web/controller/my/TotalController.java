package com.ruoyi.web.controller.my;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.Total;
import com.ruoyi.common.pojo.Works;
import com.ruoyi.system.service.TotalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.xml.ws.Action;
import java.util.List;

@RestController
@RequestMapping("/total")
public class TotalController extends BaseController {
    @Autowired
    private TotalService totalService;

    @GetMapping("/getAll")
    public TableDataInfo getAll(Total total){
        startPage();
        List<Total> list = totalService.getAll(total);
        return getDataTable(list);
    }
     @GetMapping("/getUserById")
    public TableDataInfo getUserById(Total total){
        startPage();
        List<Total> list = totalService.getUserById(total);
        return getDataTable(list);
    }


  @GetMapping("/addScore")
    public void addScore(Total total){
   totalService.addScore(total);
    }
@GetMapping("/saveRemark")
    public void saveRemark(Total total){
   totalService.saveRemark(total);
    }

}
