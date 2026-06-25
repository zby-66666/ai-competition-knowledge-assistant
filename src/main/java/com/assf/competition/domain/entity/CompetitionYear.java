package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("competition_year")
public class CompetitionYear {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long competitionId;
    
    private Integer year;
    
    private Integer formType;
    
    private Boolean isOpen;
    
    private LocalDateTime applyStartAt;
    
    private LocalDateTime applyEndAt;
    
    private Long reviewTeacherUserId;
    
    private String remark;
    
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
}
