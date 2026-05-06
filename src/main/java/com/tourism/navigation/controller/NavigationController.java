package com.tourism.navigation.controller;

import com.tourism.common.Result;
import com.tourism.navigation.dto.NavRequest;
import com.tourism.navigation.dto.NavResultVO;
import com.tourism.navigation.service.NavigationService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/navigation")
public class NavigationController {

    private final NavigationService navigationService;

    public NavigationController(NavigationService navigationService) {
        this.navigationService = navigationService;
    }

    /**
     * 单点最短路径（Dijkstra）
     */
    @PostMapping("/shortest")
    public Result<NavResultVO> shortestPath(@RequestBody NavRequest req) {
        if (req.getFromId() == null || req.getToId() == null) {
            return Result.badRequest("请设置起点和终点");
        }
        return Result.success(navigationService.shortestPath(
                req.getFromId(), req.getToId(), req.getStrategy(), req.getTransport()));
    }

    /**
     * 多点路径规划（TSP 近似）
     */
    @PostMapping("/multi")
    public Result<NavResultVO> multiPointPath(@RequestBody NavRequest req) {
        if (req.getIds() == null || req.getIds().size() < 2) {
            return Result.badRequest("至少需要选择2个景点");
        }
        return Result.success(navigationService.multiPointPath(
                req.getIds(), req.getFromId(), req.getStrategy()));
    }
}
