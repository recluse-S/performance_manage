package com.ruoyi.web.controller.my;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping("/getAll")
    public List<SysUser> getAll(){
        return userService.getAll();
    }

    @GetMapping("/getLeader")
    public List<SysUser> getLeader(){
        return userService.getLeader();
    }
 @GetMapping("/getLeader1")
    public List<SysUser> getLeader1(){
        return userService.getLeader1();
    }

}
