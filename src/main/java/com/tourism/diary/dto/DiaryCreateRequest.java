package com.tourism.diary.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DiaryCreateRequest {
    @NotBlank(message = "标题不能为空")
    private String title;

    private String content;
    private String coverImage;
    private String location;
    private Integer isPublic = 1;
}
