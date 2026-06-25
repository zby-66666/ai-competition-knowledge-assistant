package com.assf.competition.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("sys_file")
public class SysFile {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String fileName;
    
    private String storagePath;
    
    private String contentType;
    
    private Long fileSize;
    
    private String sha256;
    
    private Long uploaderUserId;
    
    private LocalDateTime createdAt;
}
