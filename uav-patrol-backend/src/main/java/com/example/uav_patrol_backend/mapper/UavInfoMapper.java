package com.example.uav_patrol_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.uav_patrol_backend.entity.UavInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UavInfoMapper extends BaseMapper<UavInfo> {
}