package com.mana.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("finances")
public class Finance {
    @TableId(type = IdType.AUTO)
    private Long financeId;
    
    private Long activityId;
    private Long clubId;
    private String category;
    private BigDecimal amount;
    private String invoiceFile;
    private String description;
    private String type;
    private String status;
    private String approverId;
    private String rejectReason;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
