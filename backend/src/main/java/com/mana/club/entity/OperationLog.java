package com.mana.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("operation_logs")
public class OperationLog {
    @TableId(type = IdType.AUTO)
    private Long logId;
    
    private String userId;
    private String userName;
    private String action;
    private String details;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
