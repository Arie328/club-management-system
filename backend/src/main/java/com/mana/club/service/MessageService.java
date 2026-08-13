package com.mana.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mana.club.entity.Message;

public interface MessageService extends IService<Message> {
    Page<Message> getMessageList(String receiverId, int page, int size, Boolean isRead);
    Long getUnreadCount(String receiverId);
    void markAsRead(Long messageId);
    void sendMessage(String receiverId, String title, String content, String type);
}
