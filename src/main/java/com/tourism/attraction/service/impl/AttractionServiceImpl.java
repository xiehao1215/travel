package com.tourism.attraction.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tourism.attraction.entity.Attraction;
import com.tourism.attraction.mapper.AttractionMapper;
import com.tourism.attraction.service.AttractionService;
import com.tourism.algorithm.HeapSortTopK;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AttractionServiceImpl implements AttractionService {

    private final AttractionMapper attractionMapper;

    public AttractionServiceImpl(AttractionMapper attractionMapper) {
        this.attractionMapper = attractionMapper;
    }

    @Override
    public List<Attraction> listAll(String category, String keyword) {
        LambdaQueryWrapper<Attraction> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Attraction::getCategory, category);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(Attraction::getName, keyword)
                    .or().like(Attraction::getDescription, keyword);
        }
        wrapper.orderByDesc(Attraction::getPopularity);
        return attractionMapper.selectList(wrapper);
    }

    @Override
    public Attraction getById(Long id) {
        return attractionMapper.selectById(id);
    }

    /**
     * 推荐算法：使用堆排序 TopK
     * strategy: popularity(热度) / rating(评分)
     */
    @Override
    public List<Attraction> getTopK(int k, String strategy) {
        List<Attraction> all = attractionMapper.selectList(null);

        // 使用堆排序提取 TopK
        if ("rating".equals(strategy)) {
            return HeapSortTopK.topK(all, k, a -> a.getRating());
        }
        // 默认按热度
        return HeapSortTopK.topK(all, k, a -> (double) a.getPopularity());
    }
}
