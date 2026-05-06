package com.tourism.user.service;

import com.tourism.user.dto.LoginRequest;
import com.tourism.user.dto.RegisterRequest;
import com.tourism.user.dto.UserVO;
import com.tourism.user.entity.User;

public interface UserService {
    UserVO register(RegisterRequest req);
    UserVO login(LoginRequest req);
    User getById(Long id);
    UserVO getCurrentUser(Long userId);
    User updateUser(Long userId, User user);
}
