package com.ruoyi.system.service.impl;

import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.system.mapper.UserMapper;
import com.ruoyi.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {
    @Autowired
    private UserMapper userMapper;

    @Override
    public List<SysUser> getAll() {
        return userMapper.getAllUser();
    }

    @Override
    public List<SysUser> getLeader() {
        return userMapper.getLeader();
    }
    @Override
    public List<SysUser> getLeader1() {
        return userMapper.getLeader1();
    }
}
