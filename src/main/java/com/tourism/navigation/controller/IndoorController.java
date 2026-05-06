package com.tourism.navigation.controller;

import com.tourism.algorithm.IndoorNavigation;
import com.tourism.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 室内导航控制器
 * 演示：内置一个 3 层场馆的室内图
 */
@RestController
@RequestMapping("/navigation/indoor")
public class IndoorController {

    private final IndoorNavigation indoorNav;

    public IndoorController() {
        this.indoorNav = buildIndoorGraph();
    }

    @PostMapping("/navigate")
    public Result<IndoorNavigation.NavResult> navigate(
            @RequestParam int fromFloor, @RequestParam int fromNodeId,
            @RequestParam int toFloor, @RequestParam int toNodeId) {
        try {
            IndoorNavigation.NavResult result = indoorNav.navigate(fromFloor, fromNodeId, toFloor, toNodeId);
            return Result.success(result);
        } catch (IllegalArgumentException e) {
            return Result.badRequest(e.getMessage());
        }
    }

    @GetMapping("/nodes")
    public Result<List<Map<String, Object>>> listNodes() {
        List<Map<String, Object>> nodes = new ArrayList<>();
        // 返回内置节点信息
        int[][] nodeDefs = {
                {1, 0, "入口"}, {1, 1, "A区"}, {1, 2, "B区"}, {1, 3, "电梯1F"},
                {2, 0, "出口"}, {2, 1, "C区"}, {2, 2, "D区"}, {2, 3, "电梯2F"},
                {3, 0, "观景台"}, {3, 1, "E区"}, {3, 2, "F区"}, {3, 3, "电梯3F"}
        };
        for (int[] def : nodeDefs) {
            Map<String, Object> node = new HashMap<>();
            node.put("floor", def[0]);
            node.put("id", def[1]);
            node.put("name", def[2]);
            nodes.add(node);
        }
        return Result.success(nodes);
    }

    /**
     * 构建一个 3 层楼室内图
     */
    private IndoorNavigation buildIndoorGraph() {
        IndoorNavigation nav = new IndoorNavigation();

        // 添加节点 (floor, id, name)
        nav.addNode(new IndoorNavigation.Node(1, 0, "入口"));
        nav.addNode(new IndoorNavigation.Node(1, 1, "A区"));
        nav.addNode(new IndoorNavigation.Node(1, 2, "B区"));
        nav.addNode(new IndoorNavigation.Node(1, 3, "电梯1F"));

        nav.addNode(new IndoorNavigation.Node(2, 0, "出口"));
        nav.addNode(new IndoorNavigation.Node(2, 1, "C区"));
        nav.addNode(new IndoorNavigation.Node(2, 2, "D区"));
        nav.addNode(new IndoorNavigation.Node(2, 3, "电梯2F"));

        nav.addNode(new IndoorNavigation.Node(3, 0, "观景台"));
        nav.addNode(new IndoorNavigation.Node(3, 1, "E区"));
        nav.addNode(new IndoorNavigation.Node(3, 2, "F区"));
        nav.addNode(new IndoorNavigation.Node(3, 3, "电梯3F"));

        // 1F 水平边
        nav.addEdge(1, 0, new IndoorNavigation.Edge(1, 1, 30, "walk"));
        nav.addEdge(1, 1, new IndoorNavigation.Edge(0, 0, 30, "walk"));
        nav.addEdge(1, 1, new IndoorNavigation.Edge(2, 2, 25, "walk"));
        nav.addEdge(1, 2, new IndoorNavigation.Edge(1, 1, 25, "walk"));
        nav.addEdge(1, 2, new IndoorNavigation.Edge(3, 3, 20, "walk"));
        nav.addEdge(1, 3, new IndoorNavigation.Edge(2, 2, 20, "walk"));

        // 2F 水平边
        nav.addEdge(2, 0, new IndoorNavigation.Edge(1, 1, 35, "walk"));
        nav.addEdge(2, 1, new IndoorNavigation.Edge(0, 0, 35, "walk"));
        nav.addEdge(2, 1, new IndoorNavigation.Edge(2, 2, 30, "walk"));
        nav.addEdge(2, 2, new IndoorNavigation.Edge(1, 1, 30, "walk"));
        nav.addEdge(2, 2, new IndoorNavigation.Edge(3, 3, 15, "walk"));
        nav.addEdge(2, 3, new IndoorNavigation.Edge(2, 2, 15, "walk"));

        // 3F 水平边
        nav.addEdge(3, 0, new IndoorNavigation.Edge(1, 1, 20, "walk"));
        nav.addEdge(3, 1, new IndoorNavigation.Edge(0, 0, 20, "walk"));
        nav.addEdge(3, 1, new IndoorNavigation.Edge(2, 2, 15, "walk"));
        nav.addEdge(3, 2, new IndoorNavigation.Edge(1, 1, 15, "walk"));
        nav.addEdge(3, 2, new IndoorNavigation.Edge(3, 3, 10, "walk"));
        nav.addEdge(3, 3, new IndoorNavigation.Edge(2, 2, 10, "walk"));

        // 垂直边（电梯）
        nav.addEdge(1, 3, new IndoorNavigation.Edge(3, 2, 5, "elevator"));
        nav.addEdge(2, 3, new IndoorNavigation.Edge(3, 3, 5, "elevator"));

        return nav;
    }
}
