package com.example.uav_patrol_backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.uav_patrol_backend.entity.SysUser;
import com.example.uav_patrol_backend.mapper.SysUserMapper;
import com.example.uav_patrol_backend.service.SysUserService;
import org.springframework.stereotype.Service;

@Service // 告诉 Spring Boot，这是一个服务类，请把它管理起来
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
}