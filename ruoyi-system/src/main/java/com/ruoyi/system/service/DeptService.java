package com.ruoyi.system.service;


import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;


import java.util.List;

public interface DeptService {
    List<SysDept> getDept();

    List<SysUser> getUser(Integer id);

    List<SysUser> getAllUser();
}
