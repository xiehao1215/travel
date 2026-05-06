package com.tourism.diary.service;

import com.tourism.diary.dto.DiaryCreateRequest;
import com.tourism.diary.dto.DiaryUpdateRequest;
import com.tourism.diary.dto.DiaryVO;
import com.tourism.diary.entity.Diary;

import java.util.List;

public interface DiaryService {
    DiaryVO create(Long userId, DiaryCreateRequest req);
    DiaryVO update(Long userId, Long diaryId, DiaryUpdateRequest req);
    void delete(Long userId, Long diaryId);
    DiaryVO getById(Long diaryId);
    List<DiaryVO> listMyDiaries(Long userId);
    List<DiaryVO> listPublicDiaries(String keyword);
    DiaryVO like(Long diaryId);
}
