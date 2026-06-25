package com.assf.competition.domain.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PasswordResetRequestDTO {
    
    @NotBlank(message = "账号不能为空")
    private String account;
    
    @NotBlank(message = "验证方式不能为空")
    private String channel; // PHONE / EMAIL
    
    @NotBlank(message = "手机号/邮箱不能为空")
    private String target;
}
