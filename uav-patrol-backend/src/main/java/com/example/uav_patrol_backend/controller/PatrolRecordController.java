package com.example.uav_patrol_backend.controller;

import com.example.uav_patrol_backend.common.Result;
import com.example.uav_patrol_backend.entity.PatrolRecord;
import com.example.uav_patrol_backend.service.IPatrolRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // 告诉 Spring，这是一个专门用来接客（收发 JSON 数据）的前台
@RequestMapping("/patrol") // 设定这个前台的专属门牌号：/patrol
public class PatrolRecordController {

    @Autowired // 自动把刚才写好的 Service (后厨) 请过来帮忙
    private IPatrolRecordService patrolRecordService;

    // 1. 🌟 新增一条巡检记录
    @PostMapping("/add")
    public Result<String> addRecord(@RequestBody PatrolRecord patrolRecord) {
        patrolRecordService.save(patrolRecord); // 这一句代码，MyBatis-Plus 自动帮你生成了复杂的 INSERT SQL！
        return Result.success("新增巡检记录成功！");
    }

    // 2. 🌟 查询所有的巡检记录
    @GetMapping("/list")
    public Result<List<PatrolRecord>> listRecords(@RequestParam(required = false) String routeName) {
        if (routeName != null && !routeName.isEmpty()) {
            // 如果带了搜索关键词，就走模糊查询
            return Result.success(patrolRecordService.query().like("route_name", routeName).list());
        }
        return Result.success(patrolRecordService.list());
    }
    
    // 3. 🌟 删除某条巡检记录（逻辑删除）
    @DeleteMapping("/delete/{id}")
    public Result<String> deleteRecord(@PathVariable Integer id) {
        patrolRecordService.removeById(id);
        return Result.success("巡检记录销毁成功！");
    }
}