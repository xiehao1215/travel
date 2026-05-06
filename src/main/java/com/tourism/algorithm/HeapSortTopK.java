package com.tourism.algorithm;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * 堆排序 TopK 算法（大顶堆）
 * 用于推荐系统：从所有景点中找出评分/热度最高的 K 个
 *
 * 时间复杂度：O(n + k·logn) 建堆 O(n)，每次取堆顶 O(logn)
 * 空间复杂度：O(n)
 */
public class HeapSortTopK {

    /**
     * 从列表中找出按评分排序的前 K 个元素
     *
     * @param items   元素列表
     * @param k       前 K 个
     * @param scorer  评分函数（提取用于比较的数值）
     * @param <T>     元素类型
     * @return TopK 列表（降序）
     */
    public static <T> List<T> topK(List<T> items, int k, ToDoubleFunction<T> scorer) {
        if (items == null || items.isEmpty() || k <= 0) {
            return new ArrayList<>();
        }

        int n = items.size();
        k = Math.min(k, n);

        // 拷贝一份用于建堆，避免修改原列表
        List<T> heap = new ArrayList<>(items);
        int size = n;

        // ---------- 建堆（构建大顶堆）----------
        // 从最后一个非叶子节点开始下沉
        for (int i = size / 2 - 1; i >= 0; i--) {
            siftDown(heap, i, size, scorer);
        }

        // ---------- 取 TopK ----------
        List<T> result = new ArrayList<>(k);
        for (int i = 0; i < k; i++) {
            // 堆顶（最大值）放入结果
            result.add(heap.get(0));

            // 将堆尾元素移到堆顶，堆大小减1，重新下沉
            heap.set(0, heap.get(size - 1));
            size--;
            if (size > 0) {
                siftDown(heap, 0, size, scorer);
            }
        }

        return result;
    }

    /**
     * 下沉操作：大顶堆
     *
     * @param heap    堆数组
     * @param index   需要下沉的节点索引
     * @param size    当前堆大小
     * @param scorer  评分函数
     */
    private static <T> void siftDown(List<T> heap, int index, int size, ToDoubleFunction<T> scorer) {
        while (true) {
            int largest = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < size && scorer.applyAsDouble(heap.get(left)) > scorer.applyAsDouble(heap.get(largest))) {
                largest = left;
            }
            if (right < size && scorer.applyAsDouble(heap.get(right)) > scorer.applyAsDouble(heap.get(largest))) {
                largest = right;
            }

            if (largest == index) {
                break; // 无需继续下沉
            }

            // 交换
            T tmp = heap.get(index);
            heap.set(index, heap.get(largest));
            heap.set(largest, tmp);

            index = largest;
        }
    }
}
