package com.mana.club.controller;

import com.mana.club.dto.ApiResponse;
import com.mana.club.entity.User;
import com.mana.club.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping("/me")
    public ApiResponse<User> getCurrentUser(@AuthenticationPrincipal String userId) {
        User user = userService.getByUserId(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return ApiResponse.success(user);
    }
    
    @PutMapping("/me")
    public ApiResponse<User> updateProfile(@AuthenticationPrincipal String userId, @RequestBody User userInfo) {
        User user = userService.getByUserId(userId);
        if (user == null) {
            return ApiResponse.error(404, "用户不存在");
        }
        if (userInfo.getName() != null) {
            user.setName(userInfo.getName());
        }
        if (userInfo.getPhone() != null) {
            user.setPhone(userInfo.getPhone());
        }
        if (userInfo.getCollege() != null) {
            user.setCollege(userInfo.getCollege());
        }
        userService.updateById(user);
        user.setPassword(null);
        return ApiResponse.success(user);
    }
}
