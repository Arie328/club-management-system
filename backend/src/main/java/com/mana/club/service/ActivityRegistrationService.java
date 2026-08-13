package com.mana.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mana.club.entity.ActivityRegistration;

public interface ActivityRegistrationService extends IService<ActivityRegistration> {
    Page<ActivityRegistration> getMyRegistrations(String userId, int page, int size);
    Page<ActivityRegistration> getRegistrationList(int page, int size, Long activityId, String status);
    ActivityRegistration register(String userId, String userName, Long activityId);
    ActivityRegistration cancel(Long registrationId, String userId);
    ActivityRegistration checkIn(Long registrationId, String userId);
    boolean isRegistered(Long activityId, String userId);
    boolean isCheckedIn(Long activityId, String userId);
}
