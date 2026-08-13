package com.mana.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mana.club.entity.Message;
import com.mana.club.mapper.MessageMapper;
import com.mana.club.service.MessageService;
import org.springframework.stereotype.Service;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {
    
    @Override
    public Page<Message> getMessageList(String receiverId, int page, int size, Boolean isRead) {
        Page<Message> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getReceiverId, receiverId);
        if (isRead != null) {
            wrapper.eq(Message::getIsRead, isRead);
        }
        wrapper.orderByDesc(Message::getCreateTime);
        return this.page(pageParam, wrapper);
    }
    
    @Override
    public Long getUnreadCount(String receiverId) {
        return this.count(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, receiverId)
                .eq(Message::getIsRead, false));
    }
    
    @Override
    public void markAsRead(Long messageId) {
        Message message = this.getById(messageId);
        if (message != null) {
            message.setIsRead(true);
            this.updateById(message);
        }
    }
    
    @Override
    public void sendMessage(String receiverId, String title, String content, String type) {
        Message message = new Message();
        message.setReceiverId(receiverId);
        message.setTitle(title);
        message.setContent(content);
        message.setType(type != null ? type : "SYSTEM");
        message.setIsRead(false);
        this.save(message);
    }
}
