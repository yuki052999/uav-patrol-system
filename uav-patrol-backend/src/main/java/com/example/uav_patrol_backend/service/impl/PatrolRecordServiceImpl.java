package com.example.uav_patrol_backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.uav_patrol_backend.entity.PatrolRecord;
import com.example.uav_patrol_backend.mapper.PatrolRecordMapper;
import com.example.uav_patrol_backend.service.IPatrolRecordService;
import org.springframework.stereotype.Service;

@Service // 极其重要！告诉 Spring 这是一个服务类，把它交给你管理
public class PatrolRecordServiceImpl extends ServiceImpl<PatrolRecordMapper, PatrolRecord> implements IPatrolRecordService {
    // 这里把 Mapper 和 Entity 拼装在一起，彻底打通经脉！
}