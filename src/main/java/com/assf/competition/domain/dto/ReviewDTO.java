package com.assf.competition.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "审核DTO")
public class ReviewDTO {
    
    @Schema(description = "审核意见")
    private String comment;
}
