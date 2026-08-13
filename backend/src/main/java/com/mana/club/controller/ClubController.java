package com.mana.club.controller;

import com.mana.club.dto.ApiResponse;
import com.mana.club.entity.Club;
import com.mana.club.service.ClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
public class ClubController {
    
    private final ClubService clubService;
    
    @GetMapping
    public ApiResponse<List<Map<String, Object>>> getClubList(
            @RequestParam(required = false) String category
    ) {
        return ApiResponse.success(clubService.getClubList(category));
    }
    
    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> getClubDetail(@PathVariable Long id) {
        return ApiResponse.success(clubService.getClubDetail(id));
    }
    
    @PostMapping
    public ApiResponse<Club> createClub(@RequestBody Club club) {
        return ApiResponse.success(clubService.createClub(club));
    }
    
    @PutMapping("/{id}")
    public ApiResponse<Club> updateClub(@PathVariable Long id, @RequestBody Club club) {
        return ApiResponse.success(clubService.updateClub(id, club));
    }
    
    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteClub(@PathVariable Long id) {
        clubService.deleteClub(id);
        return ApiResponse.success();
    }
}
