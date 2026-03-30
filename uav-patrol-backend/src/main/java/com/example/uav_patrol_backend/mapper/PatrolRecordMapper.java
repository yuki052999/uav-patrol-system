package com.example.uav_patrol_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.uav_patrol_backend.entity.PatrolRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper // 加上这个注解，Spring 就会认得它是一个 Mapper
public interface PatrolRecordMapper extends BaseMapper<PatrolRecord> {
    // 继承了 BaseMapper，里面已经自带了十几个增删改查的绝招！
}