package com.tourism.navigation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tourism.algorithm.Dijkstra;
import com.tourism.algorithm.TspApprox;
import com.tourism.attraction.entity.Attraction;
import com.tourism.attraction.entity.Path;
import com.tourism.attraction.mapper.AttractionMapper;
import com.tourism.attraction.mapper.PathMapper;
import com.tourism.navigation.dto.NavResultVO;
import com.tourism.navigation.service.NavigationService;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class NavigationServiceImpl implements NavigationService {

    private final AttractionMapper attractionMapper;
    private final PathMapper pathMapper;

    public NavigationServiceImpl(AttractionMapper attractionMapper, PathMapper pathMapper) {
        this.attractionMapper = attractionMapper;
        this.pathMapper = pathMapper;
    }

    /**
     * 单点最短路径（Dijkstra）
     */
    @Override
    public NavResultVO shortestPath(Long fromId, Long toId, String strategy, String transport) {
        // 1. 获取所有景点
        List<Attraction> attractions = attractionMapper.selectList(null);
        if (attractions.isEmpty()) throw new IllegalArgumentException("没有景点数据");

        // 2. 景点ID → 索引映射
        Map<Long, Integer> idToIdx = new HashMap<>();
        for (int i = 0; i < attractions.size(); i++) {
            idToIdx.put(attractions.get(i).getId(), i);
        }

        // 3. 构建邻接表
        List<List<Dijkstra.Edge>> graph = buildGraph(attractions, transport, strategy);

        // 4. 执行 Dijkstra
        Integer sourceIdx = idToIdx.get(fromId);
        if (sourceIdx == null) throw new IllegalArgumentException("起点景点不存在");
        Dijkstra.DijkstraResult result = Dijkstra.shortestPath(graph, sourceIdx);

        // 5. 解析路径
        Integer targetIdx = idToIdx.get(toId);
        if (targetIdx == null) throw new IllegalArgumentException("终点景点不存在");

        if (result.dist[targetIdx] == Double.MAX_VALUE) {
            throw new IllegalArgumentException("无法找到可达路径");
        }

        List<Integer> pathIndices = result.getPath(targetIdx);
        List<Long> pathIds = pathIndices.stream()
                .map(i -> attractions.get(i).getId())
                .collect(Collectors.toList());
        List<String> pathNames = pathIndices.stream()
                .map(i -> attractions.get(i).getName())
                .collect(Collectors.toList());

        double totalDist = result.dist[targetIdx];
        int duration = (int) (totalDist / 0.075); // 估算步行速度 4.5km/h

        return new NavResultVO(pathIds, pathNames, totalDist, duration,
                String.format("从「%s」到「%s」，最短距离 %.1f 公里，预计 %d 分钟",
                        attractions.get(sourceIdx).getName(),
                        attractions.get(targetIdx).getName(),
                        totalDist, duration));
    }

    /**
     * 多点路径规划（TSP 近似）
     */
    @Override
    public NavResultVO multiPointPath(List<Long> ids, Long startId, String strategy) {
        if (ids == null || ids.size() < 2) {
            throw new IllegalArgumentException("至少需要2个景点");
        }

        // 确保起点在列表中
        if (startId != null && !ids.contains(startId)) {
            ids.add(0, startId);
        }

        // 1. 获取景点信息
        List<Attraction> attractions = attractionMapper.selectList(
                new LambdaQueryWrapper<Attraction>().in(Attraction::getId, ids));
        if (attractions.size() != ids.size()) {
            throw new IllegalArgumentException("部分景点不存在");
        }

        // 2. 构建景点顺序映射
        Map<Long, Integer> idToPos = new HashMap<>();
        List<Attraction> ordered = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            Long id = ids.get(i);
            int finalI = i;
            Attraction a = attractions.stream()
                    .filter(att -> att.getId().equals(id))
                    .findFirst().orElse(null);
            if (a != null) {
                idToPos.put(id, ordered.size());
                ordered.add(a);
            }
        }

        int n = ordered.size();

        // 3. 构建距离矩阵
        double[][] distMatrix = buildDistMatrix(ordered, strategy);

        // 4. 计算 TSP 近似解
        int startPos = 0;
        if (startId != null && idToPos.containsKey(startId)) {
            startPos = idToPos.get(startId);
        }
        TspApprox.TspResult tspResult = TspApprox.solve(distMatrix, startPos);

        // 5. 转换为结果
        List<Long> resultIds = new ArrayList<>();
        List<String> resultNames = new ArrayList<>();
        Set<Long> added = new HashSet<>();

        for (int idx : tspResult.path) {
            if (idx >= 0 && idx < ordered.size()) {
                Long id = ordered.get(idx).getId();
                if (!added.contains(id)) {
                    resultIds.add(id);
                    resultNames.add(ordered.get(idx).getName());
                    added.add(id);
                }
            }
        }

        return new NavResultVO(resultIds, resultNames, tspResult.totalDistance, 0,
                String.format("多点游览路线共 %d 个景点，总路程 %.1f 公里",
                        resultIds.size(), tspResult.totalDistance));
    }

    /**
     * 构建图的邻接表（用于 Dijkstra）
     */
    private List<List<Dijkstra.Edge>> buildGraph(List<Attraction> attractions,
                                                  String transport, String strategy) {
        int n = attractions.size();
        List<Path> paths = pathMapper.selectList(null);

        Map<Long, Integer> idToIdx = new HashMap<>();
        for (int i = 0; i < n; i++) {
            idToIdx.put(attractions.get(i).getId(), i);
        }

        List<List<Dijkstra.Edge>> graph = new ArrayList<>(n);
        for (int i = 0; i < n; i++) graph.add(new ArrayList<>());

        for (Path p : paths) {
            Integer fromIdx = idToIdx.get(p.getFromAttractionId());
            Integer toIdx = idToIdx.get(p.getToAttractionId());
            if (fromIdx == null || toIdx == null) continue;

            // 交通方式过滤
            if (transport != null && !p.getTransport().equals(transport)) continue;

            // 权重选择：shortest 用距离，fastest 用时间
            double weight = "fastest".equals(strategy) && p.getDuration() != null
                    ? p.getDuration() : p.getDistance();

            graph.get(fromIdx).add(new Dijkstra.Edge(toIdx, weight));
            // 无向图：双向添加
            graph.get(toIdx).add(new Dijkstra.Edge(fromIdx, weight));
        }

        return graph;
    }

    /**
     * 构建景点间距离矩阵（用于 TSP）
     */
    private double[][] buildDistMatrix(List<Attraction> attractions, String strategy) {
        int n = attractions.size();
        double[][] matrix = new double[n][n];

        List<Path> paths = pathMapper.selectList(null);

        // 初始化：距离为无穷大
        for (int i = 0; i < n; i++) {
            Arrays.fill(matrix[i], Double.MAX_VALUE);
            matrix[i][i] = 0;
        }

        // 填入已知路径
        for (Path p : paths) {
            int from = -1, to = -1;
            for (int i = 0; i < n; i++) {
                if (attractions.get(i).getId().equals(p.getFromAttractionId())) from = i;
                if (attractions.get(i).getId().equals(p.getToAttractionId())) to = i;
            }
            if (from >= 0 && to >= 0) {
                double weight = "fastest".equals(strategy) && p.getDuration() != null
                        ? p.getDuration() : p.getDistance();
                matrix[from][to] = Math.min(matrix[from][to], weight);
                matrix[to][from] = Math.min(matrix[to][from], weight);
            }
        }

        return matrix;
    }
}
