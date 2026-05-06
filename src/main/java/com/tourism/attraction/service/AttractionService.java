package com.tourism.attraction.service;

import com.tourism.attraction.entity.Attraction;

import java.util.List;

public interface AttractionService {
    List<Attraction> listAll(String category, String keyword);
    Attraction getById(Long id);
    List<Attraction> getTopK(int k, String strategy);
}
