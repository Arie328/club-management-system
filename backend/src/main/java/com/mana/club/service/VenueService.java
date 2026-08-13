package com.mana.club.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mana.club.entity.Venue;

import java.util.List;
import java.util.Map;

public interface VenueService extends IService<Venue> {
    List<Map<String, Object>> getVenueList(String area);
    Map<String, Object> getVenueDetail(Long venueId);
    Venue createVenue(Venue venue);
    Venue updateVenue(Long venueId, Venue venue);
    void deleteVenue(Long venueId);
}
