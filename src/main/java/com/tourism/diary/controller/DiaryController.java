package com.tourism.diary.controller;

import com.tourism.common.Result;
import com.tourism.diary.dto.DiaryCreateRequest;
import com.tourism.diary.dto.DiaryUpdateRequest;
import com.tourism.diary.dto.DiaryVO;
import com.tourism.diary.service.DiaryService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/diary")
public class DiaryController {

    private final DiaryService diaryService;

    public DiaryController(DiaryService diaryService) {
        this.diaryService = diaryService;
    }

    @PostMapping
    public Result<DiaryVO> create(HttpServletRequest request,
                                  @Valid @RequestBody DiaryCreateRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.created(diaryService.create(userId, req));
    }

    @PutMapping("/{id}")
    public Result<DiaryVO> update(HttpServletRequest request,
                                  @PathVariable Long id,
                                  @RequestBody DiaryUpdateRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(diaryService.update(userId, id, req));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request,
                               @PathVariable Long id) {
        Long userId = (Long) request.getAttribute("userId");
        diaryService.delete(userId, id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<DiaryVO> getById(@PathVariable Long id) {
        return Result.success(diaryService.getById(id));
    }

    @GetMapping("/my")
    public Result<List<DiaryVO>> myDiaries(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(diaryService.listMyDiaries(userId));
    }

    @GetMapping("/public")
    public Result<List<DiaryVO>> publicDiaries(
            @RequestParam(required = false) String keyword) {
        return Result.success(diaryService.listPublicDiaries(keyword));
    }

    @PostMapping("/{id}/like")
    public Result<DiaryVO> like(@PathVariable Long id) {
        return Result.success(diaryService.like(id));
    }
}
