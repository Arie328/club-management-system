package com.mana.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mana.club.dto.ApiResponse;
import com.mana.club.entity.Message;
import com.mana.club.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {
    
    private final MessageService messageService;
    
    @GetMapping
    public ApiResponse<Page<Message>> getMessageList(
            @AuthenticationPrincipal String userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Boolean isRead
    ) {
        return ApiResponse.success(messageService.getMessageList(userId, page, size, isRead));
    }
    
    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount(@AuthenticationPrincipal String userId) {
        return ApiResponse.success(messageService.getUnreadCount(userId));
    }
    
    @PutMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        messageService.markAsRead(id);
        return ApiResponse.success();
    }
    
    @PostMapping("/send")
    public ApiResponse<Void> sendMessage(@RequestBody Message message) {
        messageService.sendMessage(
                message.getReceiverId(),
                message.getTitle(),
                message.getContent(),
                message.getType()
        );
        return ApiResponse.success();
    }
}
