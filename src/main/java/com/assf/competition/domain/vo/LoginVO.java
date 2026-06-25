package com.assf.competition.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "登录响应")
public class LoginVO {
    
    @Schema(description = "JWT Token")
    private String token;
    
    @Schema(description = "用户角色")
    private String role;
    
    @Schema(description = "用户ID")
    private Long userId;
}
