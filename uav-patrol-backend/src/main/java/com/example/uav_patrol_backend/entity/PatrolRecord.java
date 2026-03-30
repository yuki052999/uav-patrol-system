package com.example.uav_patrol_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("patrol_record")
public class PatrolRecord {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer uavId;
    private String routeName;
    private String taskType;
    private String routeCoordinates;
    private String trafficDataSnapshot;
    private String imageUrl; // 抓拍图片地址
}