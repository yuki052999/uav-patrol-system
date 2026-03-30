package com.example.uav_patrol_backend.controller;

import com.example.uav_patrol_backend.common.Result;
import com.example.uav_patrol_backend.entity.SysUser;
import com.example.uav_patrol_backend.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController // 告诉 Spring Boot 这是一个专门返回数据的接口类
@RequestMapping("/user") // 这个控制器的基础路由路径是 /user
public class SysUserController {

    @Autowired // 自动把刚才写的 Service 服务员“请”过来帮忙
    private SysUserService sysUserService;

    // 你的第一个测试接口：获取所有用户列表
   @GetMapping("/list")
    public Result<List<SysUser>> getUserList() {
        // 先查出数据
        List<SysUser> list = sysUserService.list();
        // 用包装盒把数据装起来，贴上 200 成功的标签，然后再返回！
        return Result.success(list);
    }
}