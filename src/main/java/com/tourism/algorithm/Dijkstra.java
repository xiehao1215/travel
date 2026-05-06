package com.tourism.algorithm;

import java.util.*;

/**
 * Dijkstra 最短路径算法（邻接表实现）
 * 用于单点 → 所有景点的最短路径规划
 *
 * 时间复杂度：O((V + E)·logV) 使用优先队列优化
 * 空间复杂度：O(V)
 */
public class Dijkstra {

    /**
     * 图的边
     */
    public static class Edge {
        public int to;       // 目标顶点索引
        public double weight; // 权重（距离/时间）

        public Edge(int to, double weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    /**
     * Dijkstra 结果
     */
    public static class DijkstraResult {
        public double[] dist;    // 最短距离数组
        public int[] prev;       // 前驱节点数组（用于回溯路径）
        public int source;       // 起点

        public DijkstraResult(double[] dist, int[] prev, int source) {
            this.dist = dist;
            this.prev = prev;
            this.source = source;
        }

        /**
         * 获取从起点到目标点的最短路径顶点列表
         */
        public List<Integer> getPath(int target) {
            LinkedList<Integer> path = new LinkedList<>();
            int cur = target;
            while (cur != -1) {
                path.addFirst(cur);
                cur = prev[cur];
            }
            return path;
        }
    }

    /**
     * 执行 Dijkstra 算法
     *
     * @param graph  邻接表：graph[i] = 从顶点 i 出发的边列表
     * @param source 起点索引
     * @return 最短路径结果
     */
    public static DijkstraResult shortestPath(List<List<Edge>> graph, int source) {
        int n = graph.size();
        double[] dist = new double[n];
        int[] prev = new int[n];
        boolean[] visited = new boolean[n];

        // 初始化
        Arrays.fill(dist, Double.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[source] = 0;

        // 优先队列 [距离, 顶点]
        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));
        pq.offer(new double[]{0, source});

        while (!pq.isEmpty()) {
            double[] cur = pq.poll();
            double d = cur[0];
            int u = (int) cur[1];

            if (visited[u]) continue;
            visited[u] = true;

            // 松弛操作
            for (Edge edge : graph.get(u)) {
                int v = edge.to;
                double w = edge.weight;
                if (!visited[v] && d + w < dist[v]) {
                    dist[v] = d + w;
                    prev[v] = u;
                    pq.offer(new double[]{dist[v], v});
                }
            }
        }

        return new DijkstraResult(dist, prev, source);
    }
}
