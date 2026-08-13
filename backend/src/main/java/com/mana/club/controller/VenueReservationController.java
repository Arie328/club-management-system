package com.mana.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mana.club.dto.ApiResponse;
import com.mana.club.entity.VenueReservation;
import com.mana.club.service.VenueReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class VenueReservationController {
    
    private final VenueReservationService reservationService;
    
    @GetMapping
    public ApiResponse<Page<Map<String, Object>>> getReservationList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long venueId
    ) {
        return ApiResponse.success(reservationService.getReservationList(page, size, status, venueId));
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getReservationDetail(@PathVariable Long id) {
        return ApiResponse.success(reservationService.getReservationDetail(id));
    }
    
    @PostMapping
    public ApiResponse<VenueReservation> createReservation(@RequestBody VenueReservation reservation) {
        return ApiResponse.success(reservationService.createReservation(reservation));
    }
    
    @PutMapping("/{id}/approve")
    public ApiResponse<VenueReservation> approveReservation(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String rejectReason
    ) {
        return ApiResponse.success(reservationService.approveReservation(id, status, rejectReason));
    }
    
    @PutMapping("/{id}/cancel")
    public ApiResponse<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ApiResponse.success();
    }
}
