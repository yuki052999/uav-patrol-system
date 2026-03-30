package com.example.uav_patrol_backend.entity;

import lombok.Data;

@Data
public class PatrolPoint {
    private Integer id;
    private String name;
    private Double lng;
    private Double lat;
}