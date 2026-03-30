package com.example.uav_patrol_backend.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        e.printStackTrace(); // 在后端控制台打印真正错误
        // 🌟 核心：统一拦截并用 Result 包装器返回给前端
        return Result.error("系统繁忙或数据异常，请稍后再试！"); 
    }
}