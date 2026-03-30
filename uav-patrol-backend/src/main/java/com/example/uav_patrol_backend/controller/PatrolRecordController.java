package com.example.uav_patrol_backend.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.uav_patrol_backend.common.Result;
import com.example.uav_patrol_backend.entity.PatrolRecord;
import com.example.uav_patrol_backend.service.IPatrolRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/patrol")
public class PatrolRecordController {

    @Autowired
    private IPatrolRecordService patrolRecordService;

    @PostMapping("/add")
    public Result<String> addRecord(@RequestBody PatrolRecord patrolRecord) {
        patrolRecordService.save(patrolRecord);
        return Result.success("新增巡检记录成功！");
    }

    // 老接口：用于地图回放全量查询不变
    @GetMapping("/list")
    public Result<List<PatrolRecord>> listRecords() {
        return Result.success(patrolRecordService.list());
    }

    // 🌟 升级：为前端表格准备的【物理真分页】接口
    @GetMapping("/page")
    public Result<Page<PatrolRecord>> pageRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String routeName) {
        Page<PatrolRecord> pageParam = new Page<>(page, size);
        if (routeName != null && !routeName.isEmpty()) {
            return Result.success(patrolRecordService.query().like("route_name", routeName).orderByDesc("id").page(pageParam));
        }
        return Result.success(patrolRecordService.query().orderByDesc("id").page(pageParam));
    }

    @DeleteMapping("/delete/{id}")
    public Result<String> deleteRecord(@PathVariable Integer id) {
        patrolRecordService.removeById(id);
        return Result.success("巡检记录销毁成功！");
    }
}