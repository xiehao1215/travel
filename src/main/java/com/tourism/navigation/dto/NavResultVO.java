package com.tourism.navigation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NavResultVO {
    private List<Long> pathIds;         // 景点ID顺序
    private List<String> pathNames;     // 景点名称顺序
    private double totalDistance;       // 总距离
    private int totalDuration;          // 总时间(分钟)
    private String description;         // 路线描述
}
