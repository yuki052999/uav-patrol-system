package com.example.uav_patrol_backend.controller;

import com.example.uav_patrol_backend.common.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/dashboard")
@CrossOrigin
public class DashboardController {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 🌟 升级 1：登录颁发 Token 通行证
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        List<Map<String, Object>> users = jdbcTemplate.queryForList(
                "SELECT * FROM sys_user_role WHERE username = ? AND password = ?",
                loginData.get("username"), loginData.get("password")
        );
        if (!users.isEmpty()) {
            Map<String, Object> user = users.get(0);
            // 生成企业级唯一 Token 并返回给前端
            user.put("token", UUID.randomUUID().toString().replaceAll("-", ""));
            return Result.success(user);
        }
        return Result.error("账号或密码错误，请检查！");
    }

    // 🌟 升级 2：指令下发并记入审计日志表
    @PostMapping("/command")
    public Result<String> sendCommand(@RequestBody Map<String, String> cmdData) {
        String uavName = cmdData.get("uavName");
        String command = cmdData.get("command");
        String operator = cmdData.get("operator");
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        
        jdbcTemplate.update("INSERT INTO sys_log (time, operator, ip, action, detail, type) VALUES (?, ?, ?, ?, ?, ?)",
                time, operator, "192.168.1.100", "指令控制", "向 [" + uavName + "] 下发 [" + command + "] 指令", "warning");
        return Result.success("指令已下发并记录");
    }

    // 🌟 升级 3：审计日志的【后端真分页】
    @GetMapping("/logs/page")
    public Result<Map<String, Object>> getLogsPage(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        int offset = (page - 1) * size;
        List<Map<String, Object>> logs = jdbcTemplate.queryForList("SELECT * FROM sys_log ORDER BY id DESC LIMIT ? OFFSET ?", size, offset);
        Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM sys_log", Integer.class);
        Map<String, Object> result = new HashMap<>();
        result.put("records", logs);
        result.put("total", total);
        return Result.success(result);
    }

    @GetMapping("/points")
    public Result<List<Map<String, Object>>> getPatrolPoints() {
        return Result.success(jdbcTemplate.queryForList("SELECT * FROM patrol_point"));
    }

    @GetMapping("/taskPie")
    public Result<List<Map<String, Object>>> getTaskPie() {
        return Result.success(jdbcTemplate.queryForList("SELECT task_type as name, COUNT(*) as value FROM patrol_record GROUP BY task_type"));
    }

    @GetMapping("/trafficLine")
    public Result<List<Map<String, Object>>> getTrafficLine() {
        return Result.success(jdbcTemplate.queryForList("SELECT '周一' as day_name, 120 as bridge_traffic, 90 as mall_traffic UNION SELECT '周二', 150, 110 UNION SELECT '周三', 110, 130 UNION SELECT '周四', 180, 160 UNION SELECT '周五', 210, 190"));
    }

    @GetMapping("/users")
    public Result<List<Map<String, Object>>> getUsers() {
        return Result.success(jdbcTemplate.queryForList("SELECT * FROM sys_user_role"));
    }
}