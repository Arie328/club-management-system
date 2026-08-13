package com.mana.club.controller;

import com.mana.club.dto.ApiResponse;
import com.mana.club.entity.Venue;
import com.mana.club.service.VenueService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/venues")
@RequiredArgsConstructor
public class VenueController {
    
    private final VenueService venueService;
    
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> getVenueList(
            @RequestParam(required = false) String area
    ) {
        return ApiResponse.success(venueService.getVenueList(area));
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getVenueDetail(@PathVariable Long id) {
        return ApiResponse.success(venueService.getVenueDetail(id));
    }
    
    @PostMapping
    public ApiResponse<Venue> createVenue(@RequestBody Venue venue) {
        return ApiResponse.success(venueService.createVenue(venue));
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Venue> updateVenue(@PathVariable Long id, @RequestBody Venue venue) {
        return ApiResponse.success(venueService.updateVenue(id, venue));
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteVenue(@PathVariable Long id) {
        venueService.deleteVenue(id);
        return ApiResponse.success();
    }
}
