package com.mana.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mana.club.entity.Activity;
import com.mana.club.entity.Club;
import com.mana.club.mapper.ActivityMapper;
import com.mana.club.mapper.ClubMapper;
import com.mana.club.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {
    
    private final ClubMapper clubMapper;
    
    @Override
    public Page<Map<String, Object>> getActivityList(int page, int size, String status, Long clubId) {
        Page<Activity> pageParam = new Page<>(page, size);
        pageParam.setSearchCount(true);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Activity::getStatus, status);
        }
        if (clubId != null) {
            wrapper.eq(Activity::getClubId, clubId);
        }
        wrapper.orderByDesc(Activity::getCreateTime);
        
        Page<Activity> activityPage = this.page(pageParam, wrapper);
        
        Page<Map<String, Object>> resultPage = new Page<>();
        resultPage.setCurrent(activityPage.getCurrent());
        resultPage.setSize(activityPage.getSize());
        resultPage.setTotal(activityPage.getTotal());
        resultPage.setPages(activityPage.getPages());
        resultPage.setRecords(activityPage.getRecords().stream().map(this::convertToMap).toList());
        
        return resultPage;
    }
    
    @Override
    public Map<String, Object> getActivityDetail(Long activityId) {
        Activity activity = this.getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        return convertToMap(activity);
    }
    
    @Override
    @Transactional
    public Activity createActivity(Activity activity) {
        activity.setStatus("DRAFT");
        this.save(activity);
        return activity;
    }
    
    @Override
    public Activity updateActivity(Long activityId, Activity activity) {
        Activity existing = this.getById(activityId);
        if (existing == null) {
            throw new RuntimeException("活动不存在");
        }
        activity.setActivityId(activityId);
        this.updateById(activity);
        return this.getById(activityId);
    }
    
    @Override
    public void deleteActivity(Long activityId) {
        Activity activity = this.getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        this.removeById(activityId);
    }
    
    @Override
    public Activity approveActivity(Long activityId, String status, String rejectReason) {
        Activity activity = this.getById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        activity.setStatus(status);
        if ("REJECTED".equals(status)) {
            activity.setRejectReason(rejectReason);
        } else {
            activity.setRejectReason(null);
        }
        this.updateById(activity);
        return this.getById(activityId);
    }
    
    private Map<String, Object> convertToMap(Activity activity) {
        Map<String, Object> map = new HashMap<>();
        map.put("activityId", activity.getActivityId());
        map.put("name", activity.getName());
        map.put("category", activity.getCategory());
        map.put("clubId", activity.getClubId());
        map.put("startTime", activity.getStartTime());
        map.put("endTime", activity.getEndTime());
        map.put("participantCount", activity.getParticipantCount());
        map.put("planFile", activity.getPlanFile());
        map.put("budget", activity.getBudget());
        map.put("status", activity.getStatus());
        map.put("rejectReason", activity.getRejectReason());
        map.put("description", activity.getDescription());
        map.put("creatorId", activity.getCreatorId());
        map.put("createTime", activity.getCreateTime());
        
        if (activity.getClubId() != null) {
            Club club = clubMapper.selectById(activity.getClubId());
            if (club != null) {
                map.put("clubName", club.getName());
            }
        }
        return map;
    }
}
