package com.ruoyi.web.controller.my;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.pojo.Performance;
import com.ruoyi.system.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dept")
public class DeptController extends BaseController {
    @Autowired
    private DeptService deptService;

    @GetMapping("/getDept")
    public TableDataInfo getDept()
    {
        List<SysDept> list = deptService.getDept();
        return getDataTable(list);
    }

    @GetMapping("/getUser/{id}")
    public TableDataInfo getUser(@PathVariable Integer id)
    {
        List<SysUser> list = deptService.getUser(id);
        return getDataTable(list);
    }
    @GetMapping("/getAllUser")
    public TableDataInfo getUser()
    {
        List<SysUser> list = deptService.getAllUser();
        return getDataTable(list);
    }
}
