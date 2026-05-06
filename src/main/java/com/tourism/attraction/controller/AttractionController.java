package com.tourism.attraction.controller;

import com.tourism.attraction.entity.Attraction;
import com.tourism.attraction.service.AttractionService;
import com.tourism.common.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/attraction")
public class AttractionController {

    private final AttractionService attractionService;

    public AttractionController(AttractionService attractionService) {
        this.attractionService = attractionService;
    }

    @GetMapping("/list")
    public Result<List<Attraction>> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        return Result.success(attractionService.listAll(category, keyword));
    }

    @GetMapping("/{id}")
    public Result<Attraction> getById(@PathVariable Long id) {
        Attraction a = attractionService.getById(id);
        if (a == null) return Result.notFound("景点不存在");
        return Result.success(a);
    }

    /**
     * 推荐接口：基于堆排序 TopK
     */
    @GetMapping("/recommend")
    public Result<List<Attraction>> recommend(
            @RequestParam(defaultValue = "5") int k,
            @RequestParam(defaultValue = "popularity") String strategy) {
        return Result.success(attractionService.getTopK(k, strategy));
    }
}
