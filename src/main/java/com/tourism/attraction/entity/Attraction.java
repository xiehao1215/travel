package com.tourism.attraction.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("attraction")
public class Attraction {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String description;
    private String address;
    private Double latitude;
    private Double longitude;
    private Integer floor;
    private String category;
    private Double rating;
    private Integer popularity;
    private String image;
    private BigDecimal price;
    private String openTime;

    @TableLogic
    private Integer deleted;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
