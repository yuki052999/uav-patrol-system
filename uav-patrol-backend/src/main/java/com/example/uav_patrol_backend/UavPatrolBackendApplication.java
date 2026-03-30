package com.example.uav_patrol_backend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.example.uav_patrol_backend.mapper")
public class UavPatrolBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(UavPatrolBackendApplication.class, args);
	}

}
