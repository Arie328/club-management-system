package com.mana.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mana.club.dto.ApiResponse;
import com.mana.club.entity.OperationLog;
import com.mana.club.entity.User;
import com.mana.club.service.OperationLogService;
import com.mana.club.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class OperationLogController {
    
    private final OperationLogService operationLogService;
    private final UserService userService;
    
    @GetMapping
    public ApiResponse<Page<OperationLog>> getLogList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String action
    ) {
        return ApiResponse.success(operationLogService.getLogList(page, size, action));
    }
    
    @PostMapping
    public ApiResponse<Void> addLog(@RequestBody OperationLog log, @AuthenticationPrincipal String userId) {
        User user = userService.getByUserId(userId);
        String userName = user != null ? user.getName() : (log.getUserName() != null ? log.getUserName() : userId);
        operationLogService.addLog(userId, userName, log.getAction(), log.getDetails());
        return ApiResponse.success();
    }
    
    @DeleteMapping("/clear")
    public ApiResponse<Void> clearLogs() {
        operationLogService.clearLogs();
        return ApiResponse.success();
    }
}
