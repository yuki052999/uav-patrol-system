package com.example.uav_patrol_backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.uav_patrol_backend.entity.UavInfo;
import com.example.uav_patrol_backend.mapper.UavInfoMapper;
import com.example.uav_patrol_backend.service.UavInfoService;
import org.springframework.stereotype.Service;

@Service
public class UavInfoServiceImpl extends ServiceImpl<UavInfoMapper, UavInfo> implements UavInfoService {
}