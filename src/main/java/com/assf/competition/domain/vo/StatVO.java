package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统计数据VO")
public class StatVO {
    
    @Schema(description = "分类名称")
    private String name;
    
    @Schema(description = "数量")
    private Long count;
    
    @Schema(description = "金额")
    private BigDecimal amount;
}
