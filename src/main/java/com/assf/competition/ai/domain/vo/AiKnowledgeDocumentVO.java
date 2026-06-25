package com.assf.competition.ai.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiKnowledgeDocumentVO {

    private String fileName;

    private String sourceType;

    private String fileType;

    private long fileSize;

    private LocalDateTime uploadedAt;
}