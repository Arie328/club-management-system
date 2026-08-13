package com.mana.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mana.club.entity.ActivityRegistration;
import com.mana.club.mapper.ActivityRegistrationMapper;
import com.mana.club.service.ActivityRegistrationService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ActivityRegistrationServiceImpl extends ServiceImpl<ActivityRegistrationMapper, ActivityRegistration> implements ActivityRegistrationService {
    
    @Override
    public Page<ActivityRegistration> getMyRegistrations(String userId, int page, int size) {
        Page<ActivityRegistration> pageParam = new Page<>(page, size);
        pageParam.setSearchCount(true);
        LambdaQueryWrapper<ActivityRegistration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityRegistration::getUserId, userId);
        wrapper.orderByDesc(ActivityRegistration::getRegisteredAt);
        Page<ActivityRegistration> result = this.page(pageParam, wrapper);
        result.setCurrent(page);
        result.setSize(size);
        result.setPages(result.getTotal() > 0 ? (int) Math.ceil((double) result.getTotal() / size) : 0);
        return result;
    }
    
    @Override
    public Page<ActivityRegistration> getRegistrationList(int page, int size, Long activityId, String status) {
        Page<ActivityRegistration> pageParam = new Page<>(page, size);
        pageParam.setSearchCount(true);
        LambdaQueryWrapper<ActivityRegistration> wrapper = new LambdaQueryWrapper<>();
        if (activityId != null) {
            wrapper.eq(ActivityRegistration::getActivityId, activityId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(ActivityRegistration::getStatus, status);
        }
        wrapper.orderByDesc(ActivityRegistration::getRegisteredAt);
        Page<ActivityRegistration> result = this.page(pageParam, wrapper);
        result.setCurrent(page);
        result.setSize(size);
        result.setPages(result.getTotal() > 0 ? (int) Math.ceil((double) result.getTotal() / size) : 0);
        return result;
    }
    
    @Override
    public ActivityRegistration register(String userId, String userName, Long activityId) {
        if (isRegistered(activityId, userId)) {
            throw new RuntimeException("您已报名该活动");
        }
        ActivityRegistration reg = new ActivityRegistration();
        reg.setActivityId(activityId);
        reg.setUserId(userId);
        reg.setUserName(userName);
        reg.setStatus("REGISTERED");
        reg.setRegisteredAt(LocalDateTime.now());
        this.save(reg);
        return reg;
    }
    
    @Override
    public ActivityRegistration cancel(Long registrationId, String userId) {
        ActivityRegistration reg = this.getById(registrationId);
        if (reg == null) {
            throw new RuntimeException("报名记录不存在");
        }
        if (!reg.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        if ("CANCELLED".equals(reg.getStatus())) {
            throw new RuntimeException("已取消的报名无法再次取消");
        }
        reg.setStatus("CANCELLED");
        this.updateById(reg);
        return reg;
    }
    
    @Override
    public ActivityRegistration checkIn(Long registrationId, String userId) {
        ActivityRegistration reg = this.getById(registrationId);
        if (reg == null) {
            throw new RuntimeException("报名记录不存在");
        }
        if (!reg.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作");
        }
        if (!"REGISTERED".equals(reg.getStatus())) {
            throw new RuntimeException("当前状态无法签到");
        }
        reg.setStatus("CHECKED_IN");
        reg.setCheckedInAt(LocalDateTime.now());
        this.updateById(reg);
        return reg;
    }
    
    @Override
    public boolean isRegistered(Long activityId, String userId) {
        return this.count(new LambdaQueryWrapper<ActivityRegistration>()
                .eq(ActivityRegistration::getActivityId, activityId)
                .eq(ActivityRegistration::getUserId, userId)
                .eq(ActivityRegistration::getStatus, "REGISTERED")) > 0;
    }
    
    @Override
    public boolean isCheckedIn(Long activityId, String userId) {
        return this.count(new LambdaQueryWrapper<ActivityRegistration>()
                .eq(ActivityRegistration::getActivityId, activityId)
                .eq(ActivityRegistration::getUserId, userId)
                .eq(ActivityRegistration::getStatus, "CHECKED_IN")) > 0;
    }
}
