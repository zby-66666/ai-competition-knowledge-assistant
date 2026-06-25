package com.assf.competition.ai.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiKnowledgeStatusVO {

    private boolean ready;

    private int segmentCount;

    private int documentCount;

    private String knowledgeLocation;

    private String chatModel;

    private String embeddingModel;
}