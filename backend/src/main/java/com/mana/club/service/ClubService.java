package com.mana.club.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mana.club.entity.Club;

import java.util.List;
import java.util.Map;

public interface ClubService extends IService<Club> {
    List<Map<String, Object>> getClubList(String category);
    Map<String, Object> getClubDetail(Long clubId);
    Club createClub(Club club);
    Club updateClub(Long clubId, Club club);
    void deleteClub(Long clubId);
}
