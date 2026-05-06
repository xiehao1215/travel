package com.tourism.attraction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tourism.attraction.entity.Attraction;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AttractionMapper extends BaseMapper<Attraction> {
}
