package com.tourism.attraction.service;

import com.tourism.attraction.entity.Attraction;

import java.util.List;

public interface FavoriteService {
    void add(Long userId, Long attractionId);
    void remove(Long userId, Long attractionId);
    boolean isFavorited(Long userId, Long attractionId);
    List<Attraction> getUserFavorites(Long userId);
}
