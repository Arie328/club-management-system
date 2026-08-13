package com.mana.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity_registrations")
public class ActivityRegistration {
    @TableId(type = IdType.AUTO)
    private Long registrationId;
    
    private Long activityId;
    private String userId;
    private String userName;
    private String status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime registeredAt;
    
    private LocalDateTime checkedInAt;
}
