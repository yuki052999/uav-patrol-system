package com.example.uav_patrol_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("uav_info")
public class UavInfo {

    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String uavName;
    
    private Integer status;
    
    private String currentLocation; // 实时坐标
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;

    @TableLogic
    private Integer delFlag;
}