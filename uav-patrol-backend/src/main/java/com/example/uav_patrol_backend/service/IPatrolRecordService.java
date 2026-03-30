package com.example.uav_patrol_backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.uav_patrol_backend.entity.PatrolRecord;

public interface IPatrolRecordService extends IService<PatrolRecord> {
    // 继承 IService，相当于拿到了业务层的标准武器库
}