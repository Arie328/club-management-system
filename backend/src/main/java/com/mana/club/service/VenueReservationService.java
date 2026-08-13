package com.mana.club.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.mana.club.entity.VenueReservation;

import java.util.Map;

public interface VenueReservationService extends IService<VenueReservation> {
    Page<Map<String, Object>> getReservationList(int page, int size, String status, Long venueId);
    Map<String, Object> getReservationDetail(Long reservationId);
    VenueReservation createReservation(VenueReservation reservation);
    VenueReservation approveReservation(Long reservationId, String status, String rejectReason);
    void cancelReservation(Long reservationId);
}
