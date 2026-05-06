package com.tourism.navigation.service;

import com.tourism.navigation.dto.NavResultVO;

import java.util.List;

public interface NavigationService {
    NavResultVO shortestPath(Long fromId, Long toId, String strategy, String transport);
    NavResultVO multiPointPath(List<Long> ids, Long startId, String strategy);
}
