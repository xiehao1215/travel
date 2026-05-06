package com.tourism.attraction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tourism.attraction.entity.Attraction;
import com.tourism.attraction.entity.Favorite;
import com.tourism.attraction.mapper.AttractionMapper;
import com.tourism.attraction.mapper.FavoriteMapper;
import com.tourism.attraction.service.FavoriteService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final AttractionMapper attractionMapper;

    public FavoriteServiceImpl(FavoriteMapper favoriteMapper, AttractionMapper attractionMapper) {
        this.favoriteMapper = favoriteMapper;
        this.attractionMapper = attractionMapper;
    }

    @Override
    public void add(Long userId, Long attractionId) {
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getAttractionId, attractionId));
        if (count > 0) return; // 已收藏
        Favorite fav = new Favorite();
        fav.setUserId(userId);
        fav.setAttractionId(attractionId);
        favoriteMapper.insert(fav);
    }

    @Override
    public void remove(Long userId, Long attractionId) {
        favoriteMapper.delete(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getAttractionId, attractionId));
    }

    @Override
    public boolean isFavorited(Long userId, Long attractionId) {
        Long count = favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId)
                        .eq(Favorite::getAttractionId, attractionId));
        return count > 0;
    }

    @Override
    public List<Attraction> getUserFavorites(Long userId) {
        List<Favorite> favorites = favoriteMapper.selectList(
                new LambdaQueryWrapper<Favorite>()
                        .eq(Favorite::getUserId, userId));
        if (favorites.isEmpty()) return List.of();

        List<Long> attractionIds = favorites.stream()
                .map(Favorite::getAttractionId)
                .collect(Collectors.toList());
        return attractionMapper.selectBatchIds(attractionIds);
    }
}
