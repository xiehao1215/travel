package com.tourism.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.tourism.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
