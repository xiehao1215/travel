package com.tourism.attraction.controller;

import com.tourism.attraction.entity.Attraction;
import com.tourism.attraction.service.FavoriteService;
import com.tourism.common.Result;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @PostMapping("/{attractionId}")
    public Result<Void> add(HttpServletRequest request, @PathVariable Long attractionId) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.add(userId, attractionId);
        return Result.success();
    }

    @DeleteMapping("/{attractionId}")
    public Result<Void> remove(HttpServletRequest request, @PathVariable Long attractionId) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.remove(userId, attractionId);
        return Result.success();
    }

    @GetMapping("/check/{attractionId}")
    public Result<Boolean> check(HttpServletRequest request, @PathVariable Long attractionId) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(favoriteService.isFavorited(userId, attractionId));
    }

    @GetMapping("/list")
    public Result<List<Attraction>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(favoriteService.getUserFavorites(userId));
    }
}
