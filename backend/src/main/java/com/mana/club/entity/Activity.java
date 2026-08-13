package com.mana.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("activities")
public class Activity {
    @TableId(type = IdType.AUTO)
    private Long activityId;
    
    private String name;
    private String category;
    private Long clubId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer participantCount;
    private String planFile;
    private BigDecimal budget;
    private String status;
    private String rejectReason;
    private String description;
    private String creatorId;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
