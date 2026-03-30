package com.example.uav_patrol_backend.controller;

import com.example.uav_patrol_backend.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin // 允许前端跨域访问
public class DashboardController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 1. 统一鉴权登录接口
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        
        // 去数据库校验账号密码
        List<Map<String, Object>> users = jdbcTemplate.queryForList(
                "SELECT * FROM sys_user_role WHERE username = ? AND password = ?",
                username, password
        );
        
        if (!users.isEmpty()) {
            return Result.success(users.get(0));
        }
        return Result.error("账号或密码错误，请检查！");
    }

    // 2. 🌟 核心接口：动态拉取 MySQL 中的巡检地点
    @GetMapping("/points")
    public Result<List<Map<String, Object>>> getPatrolPoints() {
        List<Map<String, Object>> points = jdbcTemplate.queryForList("SELECT * FROM patrol_point");
        return Result.success(points);
    }

    // 3. ECharts 图表数据：任务类型占比饼图
    @GetMapping("/taskPie")
    public Result<List<Map<String, Object>>> getTaskPie() {
        List<Map<String, Object>> data = jdbcTemplate.queryForList(
                "SELECT task_type as name, COUNT(*) as value FROM patrol_record GROUP BY task_type"
        );
        return Result.success(data);
    }

    // 4. ECharts 图表数据：重点路段车流量折线图模拟
    @GetMapping("/trafficLine")
    public Result<List<Map<String, Object>>> getTrafficLine() {
        List<Map<String, Object>> data = jdbcTemplate.queryForList(
                "SELECT '周一' as day_name, 120 as bridge_traffic, 90 as mall_traffic " +
                "UNION SELECT '周二', 150, 110 " +
                "UNION SELECT '周三', 110, 130 " +
                "UNION SELECT '周四', 180, 160 " +
                "UNION SELECT '周五', 210, 190"
        );
        return Result.success(data);
    }

    // 5. 获取系统用户角色列表（用于第四页系统设置展示）
    @GetMapping("/users")
    public Result<List<Map<String, Object>>> getUsers() {
        List<Map<String, Object>> users = jdbcTemplate.queryForList("SELECT * FROM sys_user_role");
        return Result.success(users);
    }

    // 6. 获取系统操作审计日志
    @GetMapping("/logs")
    public Result<List<Map<String, Object>>> getLogs() {
        // 如果你的数据库里有 sys_log 表，就查它。没有的话这里返回空数组防止报错
        try {
            List<Map<String, Object>> logs = jdbcTemplate.queryForList("SELECT * FROM sys_log ORDER BY time DESC LIMIT 50");
            return Result.success(logs);
        } catch (Exception e) {
            return Result.success(null);
        }
    }
}