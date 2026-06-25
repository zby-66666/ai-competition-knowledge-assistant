package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "文件信息VO")
public class FileVO {
    
    @Schema(description = "文件ID")
    private Long id;
    
    @Schema(description = "文件名")
    private String fileName;
    
    @Schema(description = "存储路径")
    private String storagePath;
    
    @Schema(description = "文件类型")
    private String contentType;
    
    @Schema(description = "文件大小")
    private Long fileSize;
    
    @Schema(description = "上传时间")
    private LocalDateTime createdAt;
}
