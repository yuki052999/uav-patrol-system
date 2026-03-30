package com.example.uav_patrol_backend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_user") // 告诉代码，这个类对应数据库里的 sys_user 表
public class SysUser {

    @TableId(type = IdType.AUTO) // 告诉代码，这是主键，而且是自增的
    private Long id;

    private String username;
    
    private String password;
    
    private String realName;
    
    private String roleKey;
    
    private Integer status;
    
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;

    @TableLogic // 告诉代码，这是逻辑删除字段（删除了标为1，没删标为0）
    private Integer delFlag;
}