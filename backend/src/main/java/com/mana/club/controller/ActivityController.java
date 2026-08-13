package com.mana.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mana.club.dto.ApiResponse;
import com.mana.club.entity.Activity;
import com.mana.club.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {
    
    private final ActivityService activityService;
    
    @GetMapping
    public ApiResponse<Page<Map<String, Object>>> getActivityList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long clubId
    ) {
        return ApiResponse.success(activityService.getActivityList(page, size, status, clubId));
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getActivityDetail(@PathVariable Long id) {
        return ApiResponse.success(activityService.getActivityDetail(id));
    }
    
    @PostMapping
    public ApiResponse<Activity> createActivity(@RequestBody Activity activity) {
        return ApiResponse.success(activityService.createActivity(activity));
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Activity> updateActivity(@PathVariable Long id, @RequestBody Activity activity) {
        return ApiResponse.success(activityService.updateActivity(id, activity));
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return ApiResponse.success();
    }
    
    @PutMapping("/{id}/approve")
    public ApiResponse<Activity> approveActivity(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String rejectReason
    ) {
        return ApiResponse.success(activityService.approveActivity(id, status, rejectReason));
    }
}
