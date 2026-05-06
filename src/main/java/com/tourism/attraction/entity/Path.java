package com.tourism.attraction.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("path")
public class Path {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long fromAttractionId;
    private Long toAttractionId;
    private Double distance;
    private Integer duration;
    private String transport;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
