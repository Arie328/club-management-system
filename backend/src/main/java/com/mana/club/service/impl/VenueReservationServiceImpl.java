package com.mana.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mana.club.entity.VenueReservation;
import com.mana.club.mapper.VenueReservationMapper;
import com.mana.club.service.VenueReservationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class VenueReservationServiceImpl extends ServiceImpl<VenueReservationMapper, VenueReservation> implements VenueReservationService {
    
    @Override
    public Page<Map<String, Object>> getReservationList(int page, int size, String status, Long venueId) {
        Page<VenueReservation> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<VenueReservation> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(VenueReservation::getStatus, status);
        }
        if (venueId != null) {
            wrapper.eq(VenueReservation::getVenueId, venueId);
        }
        wrapper.orderByDesc(VenueReservation::getCreateTime);
        
        Page<VenueReservation> reservationPage = this.page(pageParam, wrapper);
        
        Page<Map<String, Object>> resultPage = new Page<>(reservationPage.getCurrent(), reservationPage.getSize(), reservationPage.getTotal());
        resultPage.setRecords(reservationPage.getRecords().stream().map(this::convertToMap).toList());
        return resultPage;
    }
    
    @Override
    public Map<String, Object> getReservationDetail(Long reservationId) {
        VenueReservation reservation = this.getById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        return convertToMap(reservation);
    }
    
    @Override
    @Transactional
    public VenueReservation createReservation(VenueReservation reservation) {
        long conflictCount = this.count(new LambdaQueryWrapper<VenueReservation>()
                .eq(VenueReservation::getVenueId, reservation.getVenueId())
                .eq(VenueReservation::getStatus, "APPROVED")
                .lt(VenueReservation::getStartTime, reservation.getEndTime())
                .gt(VenueReservation::getEndTime, reservation.getStartTime()));
        if (conflictCount > 0) {
            throw new RuntimeException("该时段场地已被预约");
        }
        reservation.setStatus("PENDING");
        this.save(reservation);
        return reservation;
    }
    
    @Override
    public VenueReservation approveReservation(Long reservationId, String status, String rejectReason) {
        VenueReservation reservation = this.getById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        reservation.setStatus(status);
        if ("REJECTED".equals(status)) {
            reservation.setRejectReason(rejectReason);
        } else {
            reservation.setRejectReason(null);
        }
        this.updateById(reservation);
        return this.getById(reservationId);
    }
    
    @Override
    public void cancelReservation(Long reservationId) {
        VenueReservation reservation = this.getById(reservationId);
        if (reservation == null) {
            throw new RuntimeException("预约不存在");
        }
        reservation.setStatus("CANCELLED");
        this.updateById(reservation);
    }
    
    private Map<String, Object> convertToMap(VenueReservation reservation) {
        Map<String, Object> map = new HashMap<>();
        map.put("reservationId", reservation.getReservationId());
        map.put("venueId", reservation.getVenueId());
        map.put("activityId", reservation.getActivityId());
        map.put("clubId", reservation.getClubId());
        map.put("userId", reservation.getUserId());
        map.put("startTime", reservation.getStartTime());
        map.put("endTime", reservation.getEndTime());
        map.put("purpose", reservation.getPurpose());
        map.put("status", reservation.getStatus());
        map.put("rejectReason", reservation.getRejectReason());
        map.put("createTime", reservation.getCreateTime());
        return map;
    }
}
