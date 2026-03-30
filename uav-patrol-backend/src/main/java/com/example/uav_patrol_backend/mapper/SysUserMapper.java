package com.example.uav_patrol_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.uav_patrol_backend.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    // 没错，里面是空的！
    // 因为继承了 BaseMapper，它已经自动拥有了对 sys_user 表的增删改查功能！
}