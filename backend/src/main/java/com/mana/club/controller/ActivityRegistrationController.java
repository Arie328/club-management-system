package com.mana.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mana.club.dto.ApiResponse;
import com.mana.club.entity.ActivityRegistration;
import com.mana.club.entity.User;
import com.mana.club.service.ActivityRegistrationService;
import com.mana.club.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class ActivityRegistrationController {
    
    private final ActivityRegistrationService registrationService;
    private final UserService userService;
    
    @GetMapping("/my")
    public ApiResponse<Page<ActivityRegistration>> getMyRegistrations(
            @AuthenticationPrincipal String userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ApiResponse.success(registrationService.getMyRegistrations(userId, page, size));
    }
    
    @GetMapping
    public ApiResponse<Page<ActivityRegistration>> getRegistrationList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.success(registrationService.getRegistrationList(page, size, activityId, status));
    }
    
    @PostMapping
    public ApiResponse<ActivityRegistration> register(
            @RequestBody Map<String, Object> data,
            @AuthenticationPrincipal String userId
    ) {
        Long activityId = Long.valueOf(data.get("activityId").toString());
        User user = userService.getByUserId(userId);
        String userName = user != null ? user.getName() : userId;
        return ApiResponse.success(registrationService.register(userId, userName, activityId));
    }
    
    @PutMapping("/{id}/cancel")
    public ApiResponse<ActivityRegistration> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal String userId
    ) {
        return ApiResponse.success(registrationService.cancel(id, userId));
    }
    
    @PutMapping("/{id}/checkin")
    public ApiResponse<ActivityRegistration> checkIn(
            @PathVariable Long id,
            @AuthenticationPrincipal String userId
    ) {
        return ApiResponse.success(registrationService.checkIn(id, userId));
    }
    
    @GetMapping("/check/{activityId}")
    public ApiResponse<Map<String, Boolean>> checkRegistration(
            @PathVariable Long activityId,
            @AuthenticationPrincipal String userId
    ) {
        boolean registered = registrationService.isRegistered(activityId, userId);
        boolean checkedIn = registrationService.isCheckedIn(activityId, userId);
        return ApiResponse.success(Map.of("registered", registered, "checkedIn", checkedIn));
    }
}
