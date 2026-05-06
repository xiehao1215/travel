package com.tourism.attraction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tourism.attraction.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
