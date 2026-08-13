package com.mana.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mana.club.entity.Venue;
import com.mana.club.mapper.VenueMapper;
import com.mana.club.service.VenueService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class VenueServiceImpl extends ServiceImpl<VenueMapper, Venue> implements VenueService {
    
    @Override
    public List<Map<String, Object>> getVenueList(String area) {
        LambdaQueryWrapper<Venue> wrapper = new LambdaQueryWrapper<>();
        if (area != null && !area.isEmpty()) {
            wrapper.eq(Venue::getArea, area);
        }
        wrapper.orderByAsc(Venue::getVenueId);
        return this.list(wrapper).stream().map(this::convertToMap).collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getVenueDetail(Long venueId) {
        Venue venue = this.getById(venueId);
        if (venue == null) {
            throw new RuntimeException("场地不存在");
        }
        return convertToMap(venue);
    }
    
    @Override
    public Venue createVenue(Venue venue) {
        this.save(venue);
        return venue;
    }
    
    @Override
    public Venue updateVenue(Long venueId, Venue venue) {
        Venue existing = this.getById(venueId);
        if (existing == null) {
            throw new RuntimeException("场地不存在");
        }
        venue.setVenueId(venueId);
        this.updateById(venue);
        return this.getById(venueId);
    }
    
    @Override
    public void deleteVenue(Long venueId) {
        Venue venue = this.getById(venueId);
        if (venue == null) {
            throw new RuntimeException("场地不存在");
        }
        this.removeById(venueId);
    }
    
    private Map<String, Object> convertToMap(Venue venue) {
        Map<String, Object> map = new HashMap<>();
        map.put("venueId", venue.getVenueId());
        map.put("name", venue.getName());
        map.put("area", venue.getArea());
        map.put("capacity", venue.getCapacity());
        map.put("facilities", venue.getFacilities());
        map.put("status", venue.getStatus());
        return map;
    }
}
