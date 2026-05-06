package com.tourism.algorithm;

import java.util.*;

/**
 * 室内导航算法（楼层间路径规划）
 *
 * 支持：同楼层内 Dijkstra 寻路 + 楼层间电梯/楼梯切换
 * 图结构：每个(fi, node) 为一个顶点
 *   同楼层水平边：连接同一楼层相邻节点
 *   垂直边（电梯/楼梯）：连接不同楼层的同一位置
 *
 * 时间复杂度：O((V+E)·logV)
 */
public class IndoorNavigation {

    /**
     * 楼层内节点
     */
    public static class Node {
        public int floor;    // 楼层
        public int id;       // 节点编号
        public String name;  // 节点名称（如"入口","电梯","A区"）

        public Node(int floor, int id, String name) {
            this.floor = floor;
            this.id = id;
            this.name = name;
        }
    }

    /**
     * 边（连接同楼层或跨楼层节点）
     */
    public static class Edge {
        public int toNodeId;   // 目标节点编号
        public int toFloor;    // 目标节点楼层
        public double weight;  // 距离/时间
        public String type;    // "walk" / "elevator" / "stairs"

        public Edge(int toNodeId, int toFloor, double weight, String type) {
            this.toNodeId = toNodeId;
            this.toFloor = toFloor;
            this.weight = weight;
            this.type = type;
        }
    }

    /**
     * 导航结果
     */
    public static class NavResult {
        public List<String> instructions;  // 导航指引列表
        public double totalDistance;       // 总距离

        public NavResult(List<String> instructions, double totalDistance) {
            this.instructions = instructions;
            this.totalDistance = totalDistance;
        }
    }

    // 图结构：key = "floor_nodeId", value = 邻接边列表
    private final Map<String, List<Edge>> graph = new HashMap<>();
    private final Map<String, Node> nodeMap = new HashMap<>();
    private final List<Node> allNodes = new ArrayList<>();

    /**
     * 添加节点
     */
    public void addNode(Node node) {
        String key = keyOf(node.floor, node.id);
        nodeMap.put(key, node);
        allNodes.add(node);
        graph.putIfAbsent(key, new ArrayList<>());
    }

    /**
     * 添加边
     */
    public void addEdge(int fromFloor, int fromNodeId, Edge edge) {
        String key = keyOf(fromFloor, fromNodeId);
        graph.computeIfAbsent(key, k -> new ArrayList<>()).add(edge);
    }

    /**
     * 从起点 floor→startId 到终点 floor→targetId 的室内导航
     */
    public NavResult navigate(int startFloor, int startId, int targetFloor, int targetId) {
        String startKey = keyOf(startFloor, startId);
        String targetKey = keyOf(targetFloor, targetId);

        if (!nodeMap.containsKey(startKey) || !nodeMap.containsKey(targetKey)) {
            throw new IllegalArgumentException("起点或终点节点不存在");
        }

        // Dijkstra 寻路
        Map<String, Double> dist = new HashMap<>();
        Map<String, String> prev = new HashMap<>();
        Map<String, Edge> prevEdge = new HashMap<>();
        Set<String> visited = new HashSet<>();

        for (String k : graph.keySet()) {
            dist.put(k, Double.MAX_VALUE);
        }
        dist.put(startKey, 0.0);

        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));
        pq.offer(new double[]{0, 0}); // [距离, 伪索引]
        List<String> keys = new ArrayList<>(graph.keySet());
        int startIdx = keys.indexOf(startKey);

        pq.clear();
        pq.offer(new double[]{0, startIdx});

        while (!pq.isEmpty()) {
            int uIdx = (int) pq.poll()[1];
            String uKey = keys.get(uIdx);
            if (visited.contains(uKey)) continue;
            visited.add(uKey);

            if (uKey.equals(targetKey)) break;

            List<Edge> edges = graph.get(uKey);
            if (edges == null) continue;

            for (Edge e : edges) {
                String vKey = keyOf(e.toFloor, e.toNodeId);
                int vIdx = keys.indexOf(vKey);
                if (vIdx < 0 || visited.contains(vKey)) continue;

                if (dist.get(uKey) + e.weight < dist.get(vKey)) {
                    dist.put(vKey, dist.get(uKey) + e.weight);
                    prev.put(vKey, uKey);
                    prevEdge.put(vKey, e);
                    pq.offer(new double[]{dist.get(vKey), vIdx});
                }
            }
        }

        if (!prev.containsKey(targetKey) && !startKey.equals(targetKey)) {
            throw new IllegalArgumentException("无法找到路径");
        }

        // 回溯路径
        LinkedList<String> pathKeys = new LinkedList<>();
        String cur = targetKey;
        while (cur != null && !cur.equals(startKey)) {
            pathKeys.addFirst(cur);
            cur = prev.get(cur);
        }
        pathKeys.addFirst(startKey);

        // 生成导航指引
        List<String> instructions = new ArrayList<>();
        double totalDist = dist.get(targetKey);

        for (int i = 0; i < pathKeys.size() - 1; i++) {
            String fromKey = pathKeys.get(i);
            String toKey = pathKeys.get(i + 1);
            Node fromNode = nodeMap.get(fromKey);
            Node toNode = nodeMap.get(toKey);
            Edge edge = prevEdge.get(toKey);

            String instruction;
            if (fromNode.floor != toNode.floor) {
                instruction = String.format("从 %s（%dF）乘坐%s到 %s（%dF），距离 %.1f米",
                        fromNode.name, fromNode.floor,
                        (edge != null ? edge.type : "垂直通道"),
                        toNode.name, toNode.floor,
                        (edge != null ? edge.weight : 0));
            } else {
                instruction = String.format("在 %dF 从 %s 到 %s，步行 %.1f米",
                        fromNode.floor, fromNode.name, toNode.name,
                        (edge != null ? edge.weight : 0));
            }
            instructions.add(instruction);
        }

        return new NavResult(instructions, totalDist);
    }

    private String keyOf(int floor, int nodeId) {
        return floor + "_" + nodeId;
    }
}
