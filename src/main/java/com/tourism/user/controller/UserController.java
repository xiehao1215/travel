package com.tourism.user.controller;

import com.tourism.common.Result;
import com.tourism.user.dto.LoginRequest;
import com.tourism.user.dto.RegisterRequest;
import com.tourism.user.dto.UserVO;
import com.tourism.user.entity.User;
import com.tourism.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public Result<UserVO> register(@Valid @RequestBody RegisterRequest req) {
        return Result.created(userService.register(req));
    }

    @PostMapping("/login")
    public Result<UserVO> login(@Valid @RequestBody LoginRequest req) {
        return Result.success(userService.login(req));
    }

    @GetMapping("/me")
    public Result<UserVO> me(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        UserVO vo = userService.getCurrentUser(userId);
        if (vo == null) return Result.notFound("用户不存在");
        return Result.success(vo);
    }

    @PutMapping("/me")
    public Result<User> updateMe(HttpServletRequest request, @RequestBody User user) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(userService.updateUser(userId, user));
    }
}
