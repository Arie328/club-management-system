package com.mana.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mana.club.entity.Activity;

import java.util.List;
import java.util.Map;

public interface ActivityService extends IService<Activity> {
    Page<Map<String, Object>> getActivityList(int page, int size, String status, Long clubId);
    Map<String, Object> getActivityDetail(Long activityId);
    Activity createActivity(Activity activity);
    Activity updateActivity(Long activityId, Activity activity);
    void deleteActivity(Long activityId);
    Activity approveActivity(Long activityId, String status, String rejectReason);
}
