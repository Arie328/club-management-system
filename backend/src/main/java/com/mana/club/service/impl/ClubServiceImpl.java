package com.mana.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mana.club.entity.Club;
import com.mana.club.entity.ClubMembers;
import com.mana.club.entity.User;
import com.mana.club.mapper.ClubMapper;
import com.mana.club.mapper.ClubMembersMapper;
import com.mana.club.mapper.UserMapper;
import com.mana.club.service.ClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClubServiceImpl extends ServiceImpl<ClubMapper, Club> implements ClubService {
    
    private final ClubMembersMapper clubMembersMapper;
    private final UserMapper userMapper;
    
    @Override
    public List<Map<String, Object>> getClubList(String category) {
        LambdaQueryWrapper<Club> wrapper = new LambdaQueryWrapper<>();
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Club::getCategory, category);
        }
        wrapper.eq(Club::getStatus, "ACTIVE");
        wrapper.orderByDesc(Club::getClubId);
        
        List<Club> clubs = this.list(wrapper);
        return clubs.stream().map(this::convertToMap).collect(Collectors.toList());
    }
    
    @Override
    public Map<String, Object> getClubDetail(Long clubId) {
        Club club = this.getById(clubId);
        if (club == null) {
            throw new RuntimeException("社团不存在");
        }
        Map<String, Object> result = convertToMap(club);
        
        List<ClubMembers> members = clubMembersMapper.selectList(
                new LambdaQueryWrapper<ClubMembers>()
                        .eq(ClubMembers::getClubId, clubId)
                        .eq(ClubMembers::getStatus, "ACTIVE")
        );
        result.put("memberCount", members.size());
        
        return result;
    }
    
    @Override
    @Transactional
    public Club createClub(Club club) {
        club.setStatus("ACTIVE");
        this.save(club);
        return club;
    }
    
    @Override
    public Club updateClub(Long clubId, Club club) {
        Club existing = this.getById(clubId);
        if (existing == null) {
            throw new RuntimeException("社团不存在");
        }
        club.setClubId(clubId);
        this.updateById(club);
        return this.getById(clubId);
    }
    
    @Override
    public void deleteClub(Long clubId) {
        Club club = this.getById(clubId);
        if (club == null) {
            throw new RuntimeException("社团不存在");
        }
        club.setStatus("DISABLED");
        this.updateById(club);
    }
    
    private Map<String, Object> convertToMap(Club club) {
        Map<String, Object> map = new HashMap<>();
        map.put("clubId", club.getClubId());
        map.put("name", club.getName());
        map.put("category", club.getCategory());
        map.put("leaderId", club.getLeaderId());
        map.put("department", club.getDepartment());
        map.put("annualBudget", club.getAnnualBudget());
        map.put("status", club.getStatus());
        map.put("description", club.getDescription());
        map.put("createTime", club.getCreateTime());
        return map;
    }
}
