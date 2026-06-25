package com.assf.competition.ai.domain.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiChatResponse {

    private String answer;

    private List<AiSourceVO> sources;

    private String modelName;
}

