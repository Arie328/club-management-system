package com.mana.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("clubs")
public class Club {
    @TableId(type = IdType.AUTO)
    private Long clubId;
    
    private String name;
    private String category;
    private String leaderId;
    private String department;
    private BigDecimal annualBudget;
    private String status;
    private String description;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
