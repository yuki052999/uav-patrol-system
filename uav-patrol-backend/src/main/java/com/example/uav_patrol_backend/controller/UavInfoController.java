package com.example.uav_patrol_backend.controller;

import com.example.uav_patrol_backend.common.Result;
import com.example.uav_patrol_backend.entity.UavInfo;
import com.example.uav_patrol_backend.service.UavInfoService;
import com.example.uav_patrol_backend.websocket.WebSocketServer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/uav") // 注意：这里的路径变成了 /uav
public class UavInfoController {

    @Autowired
    private UavInfoService uavInfoService;

    // 接口1：获取所有无人机列表
    @GetMapping("/list")
    public Result<List<UavInfo>> getUavList() {
        return Result.success(uavInfoService.list());
    }

    // 接口2：新增一台无人机（不需要去 Navicat 手敲了，直接通过代码添加！）
    @PostMapping("/add")
    public Result<String> addUav(@RequestBody UavInfo uavInfo) {
        uavInfoService.save(uavInfo);
        WebSocketServer.broadcastMessage("REFRESH");
        return Result.success("新增无人机成功！");
    }

    // 接口3：修改无人机状态或信息 (使用 PUT 请求)
    @PutMapping("/update")
    public Result<String> updateUav(@RequestBody UavInfo uavInfo) {
        // MyBatis-Plus 绝技：只要你传进来的数据里包含了 ID，它就会自动去数据库里找到那条数据，并把其他字段更新掉！
        uavInfoService.updateById(uavInfo);
        WebSocketServer.broadcastMessage("REFRESH");
        return Result.success("修改无人机信息成功！");
    }

    // 接口4：报废/删除无人机 (使用 DELETE 请求)
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteUav(@PathVariable Long id) {
        // 根据你在地址栏传过来的 ID 进行删除
        uavInfoService.removeById(id);
        return Result.success("删除无人机成功！");
    }
}