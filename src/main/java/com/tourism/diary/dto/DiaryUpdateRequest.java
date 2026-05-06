package com.tourism.diary.dto;

import lombok.Data;

@Data
public class DiaryUpdateRequest {
    private String title;
    private String content;
    private String coverImage;
    private String location;
    private Integer isPublic;
}
