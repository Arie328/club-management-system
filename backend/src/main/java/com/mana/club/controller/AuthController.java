package com.mana.club.controller;

import com.mana.club.dto.ApiResponse;
import com.mana.club.dto.LoginRequest;
import com.mana.club.dto.RegisterRequest;
import com.mana.club.entity.User;
import com.mana.club.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    
    @PostMapping("/login")
    public ApiResponse<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        Map<String, Object> result = userService.login(request);
        return ApiResponse.success(result);
    }
    
    @PostMapping("/register")
    public ApiResponse<User> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request);
        user.setPassword(null);
        return ApiResponse.success(user);
    }
    
    @GetMapping("/me")
    public ApiResponse<User> getCurrentUser(@AuthenticationPrincipal String userId) {
        User user = userService.getByUserId(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return ApiResponse.success(user);
    }
}
