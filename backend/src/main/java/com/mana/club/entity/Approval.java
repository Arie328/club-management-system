package com.mana.club.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("approvals")
public class Approval {
    @TableId(type = IdType.AUTO)
    private Long approvalId;
    
    private String type;
    private Long targetId;
    private String approverId;
    private String status;
    private String comment;
    private LocalDateTime approveTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
