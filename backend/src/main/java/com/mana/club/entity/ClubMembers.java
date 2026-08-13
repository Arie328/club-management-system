package com.mana.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("club_members")
public class ClubMembers {
    @TableId(type = IdType.AUTO)
    private Long memberId;
    
    private Long clubId;
    private String userId;
    private String position;
    private LocalDateTime joinTime;
    private String status;
}
