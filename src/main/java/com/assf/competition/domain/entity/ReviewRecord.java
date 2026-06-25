package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("review_record")
public class ReviewRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long submissionId;
    
    private Long reviewerUserId;
    
    private Integer action;
    
    private String comment;
    
    private LocalDateTime createdAt;
}
