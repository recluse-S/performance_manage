package com.ruoyi.system.mapper;

import com.ruoyi.common.core.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {
    List<SysUser> getUser(Integer id);

    List<SysUser> getAllUser();

    List<SysUser> getLeader();

    List<SysUser> getLeader1();
}
