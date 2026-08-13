package com.mana.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("venues")
public class Venue {
    @TableId(type = IdType.AUTO)
    private Long venueId;
    
    private String name;
    private String area;
    private Integer capacity;
    private String facilities;
    private String status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
