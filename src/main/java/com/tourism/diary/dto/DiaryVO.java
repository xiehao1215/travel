package com.tourism.diary.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DiaryVO {
    private Long id;
    private Long userId;
    private String authorName;
    private String authorAvatar;
    private String title;
    private String content;
    private String coverImage;
    private String location;
    private Integer isPublic;
    private Integer viewCount;
    private Integer likeCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
