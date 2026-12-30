package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.entity.SysDept;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.pojo.Performance;
import com.ruoyi.system.mapper.DeptMapper;
import com.ruoyi.system.mapper.UserMapper;
import com.ruoyi.system.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeptServiceImpl implements DeptService {

    @Autowired
    private DeptMapper deptMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<SysDept> getDept() {
        return deptMapper.getDept();
    }

    @Override
    public List<SysUser> getUser(Integer id) {
        return userMapper.getUser(id);
    }

    @Override
    public List<SysUser> getAllUser() {
        return userMapper.getAllUser();
    }
}
