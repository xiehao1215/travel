package com.tourism.algorithm;

import java.util.*;

/**
 * TSP 近似算法（基于最小生成树 + 前序遍历）
 * 用于多点路径规划：给定多个景点，找出一条近似最短的环形游览路线
 *
 * 理论保证：2-近似比（最优解的 2 倍以内）
 * 时间复杂度：O(V²) 使用 Prim 算法构建 MST
 * 空间复杂度：O(V²) 存储完整邻接矩阵（景点少时适用）
 */
public class TspApprox {

    /**
     * TSP 近似结果
     */
    public static class TspResult {
        public List<Integer> path;      // 游览顺序（顶点索引列表）
        public double totalDistance;    // 总距离

        public TspResult(List<Integer> path, double totalDistance) {
            this.path = path;
            this.totalDistance = totalDistance;
        }
    }

    /**
     * 计算 TSP 近似解
     * 策略：MST-based 近似
     *
     * @param distMatrix 距离矩阵 distMatrix[i][j] = 景点 i 到 j 的距离
     * @param start      起始景点索引
     * @return 游览顺序和总距离
     */
    public static TspResult solve(double[][] distMatrix, int start) {
        int n = distMatrix.length;
        if (n == 0) return new TspResult(new ArrayList<>(), 0);
        if (n == 1) return new TspResult(List.of(start), 0);

        // Step 1: Prim 算法构建最小生成树 (MST)
        List<List<Integer>> mst = primMST(distMatrix, n);

        // Step 2: 从起点 DFS 前序遍历 MST，得到游览顺序
        List<Integer> path = new ArrayList<>();
        boolean[] visited = new boolean[n];
        dfsPreorder(mst, start, visited, path);

        // Step 3: 回到起点形成回路
        path.add(start);

        // Step 4: 计算总距离
        double totalDistance = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            totalDistance += distMatrix[path.get(i)][path.get(i + 1)];
        }

        return new TspResult(path, totalDistance);
    }

    /**
     * Prim 算法构建最小生成树
     * 返回邻接表表示的 MST
     */
    private static List<List<Integer>> primMST(double[][] distMatrix, int n) {
        boolean[] inMST = new boolean[n];
        double[] key = new double[n];
        int[] parent = new int[n];

        Arrays.fill(key, Double.MAX_VALUE);
        Arrays.fill(parent, -1);
        key[0] = 0;

        // [权重, 顶点]
        PriorityQueue<double[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));
        pq.offer(new double[]{0, 0});

        while (!pq.isEmpty()) {
            int u = (int) pq.poll()[1];
            if (inMST[u]) continue;
            inMST[u] = true;

            for (int v = 0; v < n; v++) {
                if (u != v && !inMST[v] && distMatrix[u][v] < key[v]) {
                    key[v] = distMatrix[u][v];
                    parent[v] = u;
                    pq.offer(new double[]{key[v], v});
                }
            }
        }

        // 构建 MST 邻接表
        List<List<Integer>> mst = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            mst.add(new ArrayList<>());
        }
        for (int v = 1; v < n; v++) {
            int u = parent[v];
            if (u != -1) {
                mst.get(u).add(v);
                mst.get(v).add(u);
            }
        }

        return mst;
    }

    /**
     * DFS 前序遍历树
     */
    private static void dfsPreorder(List<List<Integer>> tree, int node,
                                     boolean[] visited, List<Integer> path) {
        visited[node] = true;
        path.add(node);
        for (int neighbor : tree.get(node)) {
            if (!visited[neighbor]) {
                dfsPreorder(tree, neighbor, visited, path);
            }
        }
    }
}
