package com.tourism.navigation.dto;

import lombok.Data;
import java.util.List;

@Data
public class NavRequest {
    private Long fromId;         // 起点景点ID
    private Long toId;           // 终点景点ID (单点路径)
    private List<Long> ids;      // 多点路径时传入景点ID列表
    private String strategy;     // 策略: shortest(最短距离) / fastest(最快时间)
    private String transport;    // walk / car
}
